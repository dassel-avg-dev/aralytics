package ph.aralytics.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.jsonwebtoken.Claims;
import ph.aralytics.backend.domain.ActivationKey;
import ph.aralytics.backend.domain.ClassEntity;
import ph.aralytics.backend.domain.Enrollment;
import ph.aralytics.backend.domain.Role;
import ph.aralytics.backend.domain.School;
import ph.aralytics.backend.domain.User;
import ph.aralytics.backend.domain.UserStatus;
import ph.aralytics.backend.exception.BadRequestException;
import ph.aralytics.backend.exception.ConflictException;
import ph.aralytics.backend.exception.InvalidCredentialsException;
import ph.aralytics.backend.exception.ResourceNotFoundException;
import ph.aralytics.backend.repository.ActivationKeyRepository;
import ph.aralytics.backend.repository.ClassRepository;
import ph.aralytics.backend.repository.EnrollmentRepository;
import ph.aralytics.backend.repository.SchoolRepository;
import ph.aralytics.backend.repository.UserRepository;
import ph.aralytics.backend.security.AuthRateLimiter;
import ph.aralytics.backend.security.JwtDenylist;
import ph.aralytics.backend.security.AuthenticatedPrincipal;
import ph.aralytics.backend.security.JwtService;
import ph.aralytics.backend.web.dto.AuthDtos;
import ph.aralytics.backend.web.dto.TeacherDtos;

@Service
public class AuthService {

    private static final char[] KEY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final ClassRepository classRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivationKeyRepository activationKeyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtDenylist jwtDenylist;
    private final ActivationTokenStore activationTokenStore;
    private final AuthenticationManager authenticationManager;
    private final DtoMapper dtoMapper;
    private final AuthRateLimiter authRateLimiter;

    public AuthService(SchoolRepository schoolRepository, UserRepository userRepository,
            ClassRepository classRepository, EnrollmentRepository enrollmentRepository,
            ActivationKeyRepository activationKeyRepository, PasswordEncoder passwordEncoder,
            JwtService jwtService, JwtDenylist jwtDenylist, ActivationTokenStore activationTokenStore,
            AuthenticationManager authenticationManager, DtoMapper dtoMapper, AuthRateLimiter authRateLimiter) {
        this.schoolRepository = schoolRepository;
        this.userRepository = userRepository;
        this.classRepository = classRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activationKeyRepository = activationKeyRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtDenylist = jwtDenylist;
        this.activationTokenStore = activationTokenStore;
        this.authenticationManager = authenticationManager;
        this.dtoMapper = dtoMapper;
        this.authRateLimiter = authRateLimiter;
    }

    /**
     * Teachers verify with institution code + faculty PIN. Students verify with institution code only.
     * Errors stay deliberately generic so callers cannot enumerate schools or keys.
     */
    public AuthDtos.VerifyKeyResponse verifyKey(AuthDtos.VerifyKeyRequest request) {
        String accessKey = request.accessKey() == null ? "" : request.accessKey().trim().toUpperCase(Locale.ROOT);
        String limiterKey = request.institutionCode() == null ? "" : request.institutionCode().trim().toLowerCase(Locale.ROOT);
        authRateLimiter.check(limiterKey);
        Role role = parseRole(request.role());
        School school = schoolRepository.findByInstitutionCodeIgnoreCase(request.institutionCode().trim())
                .orElseThrow(() -> {
                    authRateLimiter.recordFailure(limiterKey);
                    return new InvalidCredentialsException(role == Role.STUDENT ? "Invalid institution code." : "Invalid institution code or access key.");
                });

        if (role == Role.TEACHER) {
            boolean issuedKey = !accessKey.isBlank() && activationKeyRepository.existsByAccessKeyAndSchoolIdAndRoleAndExpiresAtAfter(
                    accessKey, school.getId(), role, OffsetDateTime.now(ZoneOffset.UTC));
            if (!issuedKey && !keyMatches(accessKey, school.getTeacherActivationKeyHash())) {
                authRateLimiter.recordFailure(limiterKey);
                throw new InvalidCredentialsException("Invalid institution code or access key.");
            }
        }
        // shortcut: student self-signup requires only a valid institution code; add issued-student-key gate when onboarding is restricted.

        ActivationTokenStore.PendingActivation pending =
                activationTokenStore.issue(school.getId(), role, accessKey);
        return new AuthDtos.VerifyKeyResponse(
                pending.token(),
                OffsetDateTime.ofInstant(pending.expiresAt(), ZoneOffset.UTC),
                role.name(),
                school.getName(),
                school.getInstitutionCode());
    }

    @Transactional
    public TeacherDtos.InviteStudentResponse inviteStudent(AuthenticatedPrincipal principal) {
        if (principal.schoolId() == null) {
            throw new BadRequestException("Teacher is not linked to a school.");
        }
        ClassEntity clazz = classRepository.findAllByTeacherIdOrderByIdAsc(principal.userId()).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No class found for this teacher."));
        if (clazz.getCode() == null || clazz.getCode().isBlank()) {
            // shortcut: code is generated once and stored; add a DB unique constraint before multi-school scale.
            String base = "CLS-" + clazz.getId();
            String code = base;
            for (int i = 1; classRepository.findFirstByCodeIgnoreCase(code).filter(c -> !c.getId().equals(clazz.getId())).isPresent(); i++) {
                code = base + "-" + i;
            }
            clazz.setCode(code);
            classRepository.save(clazz);
        }
        return new TeacherDtos.InviteStudentResponse(clazz.getCode(), clazz.getName());
    }

    @Transactional
    public AuthDtos.AuthResponse activate(AuthDtos.ActivateRequest request) {
        ActivationTokenStore.PendingActivation pending = activationTokenStore.peek(request.activationToken())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Activation token is invalid, expired, or has already been used."));

        School school = schoolRepository.findById(pending.schoolId())
                .orElseThrow(() -> new ResourceNotFoundException("School not found for this activation token."));

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String requestedUsername = request.username() == null ? "" : request.username().trim();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists.");
        }
        if (userRepository.existsByEmailIgnoreCase(requestedUsername)) {
            throw new BadRequestException("Username must not match an email address.");
        }
        // Seeded school keys have no invite row; a teacher-issued key is consumed once.
        // shortcut: duplicate unused rows may exist from seed/test clicks; pick one and ignore extras, add unique constraint cleanup before production.
        ActivationKey invitation = pending.accessKey().isBlank() ? null : activationKeyRepository
                .findAvailableForUpdate(pending.accessKey(), school.getId(), pending.role(), now)
                .stream().findFirst().orElse(null);
        User user = new User();
        user.setEmail(email);
        user.setUsername(uniqueUsername(requestedUsername, email));
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setSchool(school);
        user.setRole(pending.role());
        user.setStatus(UserStatus.ACTIVE);
        user.setCreatedAt(now);

        User activated;
        try {
            activated = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("An account with this email or username already exists.");
        }
        // Consume only after the user is stored; a rejected attempt keeps the token.
        if (activationTokenStore.consume(request.activationToken()).isEmpty()) {
            throw new InvalidCredentialsException(
                    "Activation token is invalid, expired, or has already been used.");
        }
        if (invitation != null) {
            activationKeyRepository.delete(invitation);
        }

        // shortcut: student self-signup no longer auto-enrolls in a class; they join via class code from dashboard.
        if (pending.role() == Role.TEACHER) {
            ClassEntity clazz = classRepository
                    .findFirstBySchoolIdAndTeacherIsNullOrderByIdAsc(school.getId())
                    .orElseGet(() -> {
                        ClassEntity created = new ClassEntity();
                        created.setName("CS Section - " + activated.getFullName());
                        created.setSchool(school);
                        return created;
                    });
            clazz.setTeacher(activated);
            classRepository.save(clazz);
        }

        return authResponse(activated);
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authRateLimiter.check(request.identifier());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.identifier().trim(), request.password()));
        } catch (AuthenticationException exception) {
            authRateLimiter.recordFailure(request.identifier());
            throw new InvalidCredentialsException("Invalid email/username or password.");
        }

        String identifier = request.identifier().trim();
        User user = userRepository.findByEmailIgnoreCase(identifier)
                .or(() -> userRepository.findByUsername(identifier))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email/username or password."));
        if (user.getStatus() == UserStatus.PENDING) {
            authRateLimiter.recordFailure(request.identifier());
            throw new InvalidCredentialsException("Invalid email/username or password.");
        }
        user.setLastLogin(OffsetDateTime.now(ZoneOffset.UTC));
        return authResponse(user);
    }

    @Transactional
    public AuthDtos.MeResponse updateProfile(Long userId, AuthDtos.ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String fullName = request.fullName() == null ? "" : request.fullName().trim();
        if (fullName.isEmpty()) {
            throw new BadRequestException("Full name is required.");
        }
        String username = request.username() == null ? "" : request.username().trim();
        if (username.isEmpty()) {
            throw new BadRequestException("Username is required.");
        }
        if (userRepository.existsByEmailIgnoreCase(username)) {
            throw new BadRequestException("Username must not match an email address.");
        }
        userRepository.findByUsername(username)
                .filter(existing -> !existing.getId().equals(userId))
                .ifPresent(existing -> {
                    throw new ConflictException("That username is already taken.");
                });

        user.setFullName(fullName);
        user.setUsername(username);
        userRepository.save(user);
        return new AuthDtos.MeResponse(dtoMapper.toUserSummary(user), classesFor(user));
    }

    @Transactional
    public AuthDtos.AuthResponse changePassword(Long userId, AuthDtos.ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (request.currentPassword() == null
                || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        String newPassword = request.newPassword();
        if (newPassword == null || !newPassword.matches("^(?=.*\\d).{8,72}$")) {
            throw new BadRequestException("New password must be 8-72 characters and contain at least one number.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
        // Bumping tokenVersion invalidates the current JWT; return a fresh one so the session stays alive.
        return authResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthDtos.MeResponse currentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return new AuthDtos.MeResponse(dtoMapper.toUserSummary(user), classesFor(user));
    }

    @Transactional(readOnly = true)
    public void logout(String bearerToken, AuthenticatedPrincipal principal) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            throw new BadRequestException("Authorization bearer token is required.");
        }
        if (principal == null) {
            throw new BadRequestException("Authenticated principal is required.");
        }
        Claims claims;
        try {
            claims = jwtService.parse(bearerToken.substring(7).trim());
        } catch (RuntimeException exception) {
            throw new BadRequestException("Invalid Authorization bearer token.");
        }
        if (!userRepository.existsById(principal.userId())) {
            throw new ResourceNotFoundException("User not found for this token.");
        }
        jwtDenylist.revoke(claims.getId(), jwtService.expirationOf(claims));
    }

    private AuthDtos.AuthResponse authResponse(User user) {
        String token = jwtService.generateToken(user);
        Claims claims = jwtService.parse(token);
        return new AuthDtos.AuthResponse(
                token,
                "Bearer",
                jwtService.expirationDateTime(claims),
                dtoMapper.toUserSummary(user),
                classesFor(user));
    }

    private List<AuthDtos.ClassSummary> classesFor(User user) {
        List<ClassEntity> classes = user.getRole() == Role.TEACHER
                ? classRepository.findAllByTeacherIdOrderByIdAsc(user.getId())
                : enrollmentRepository.findAllByStudentId(user.getId()).stream()
                        .map(Enrollment::getClazz)
                        .toList();
        return classes.stream().map(dtoMapper::toClassSummary).toList();
    }

    private String uniqueUsername(String requested, String email) {
        String base = requested == null || requested.isBlank() ? email : requested.trim();
        base = base.length() > 64 ? base.substring(0, 64) : base;
        if (!userRepository.existsByUsername(base)) {
            return base;
        }
        int suffix = 2;
        String candidate = base;
        while (userRepository.existsByUsername(candidate)) {
            String suffixText = "-" + suffix++;
            candidate = base.substring(0, Math.min(base.length(), 64 - suffixText.length())) + suffixText;
        }
        return candidate;
    }

    private Role parseRole(String rawRole) {
        if (rawRole == null) {
            throw new BadRequestException("Role is required.");
        }
        return switch (rawRole.trim().toUpperCase()) {
            case "STUDENT" -> Role.STUDENT;
            case "TEACHER", "EDUCATOR" -> Role.TEACHER;
            default -> throw new BadRequestException("Role must be STUDENT or TEACHER.");
        };
    }

    private boolean keyMatches(String provided, String storedHash) {
        if (provided == null || storedHash == null) {
            return false;
        }
        return MessageDigest.isEqual(
                sha256Hex(provided).getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }

    // Activation keys are high-entropy secrets; a fast hash is enough and keeps verify-key cheap.
    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
