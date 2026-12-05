package ph.aralytics.backend.service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ph.aralytics.backend.domain.ClassEntity;
import ph.aralytics.backend.domain.Enrollment;
import ph.aralytics.backend.domain.Quiz;
import ph.aralytics.backend.domain.QuizStatus;
import ph.aralytics.backend.domain.Submission;
import ph.aralytics.backend.domain.User;
import ph.aralytics.backend.exception.BadRequestException;
import ph.aralytics.backend.exception.ConflictException;
import ph.aralytics.backend.exception.ResourceNotFoundException;
import ph.aralytics.backend.repository.ClassRepository;
import ph.aralytics.backend.repository.EnrollmentRepository;
import ph.aralytics.backend.repository.ProgressRecordRepository;
import ph.aralytics.backend.repository.QuizRepository;
import ph.aralytics.backend.repository.SubmissionRepository;
import ph.aralytics.backend.repository.UserRepository;
import ph.aralytics.backend.web.dto.CommonDtos;
import ph.aralytics.backend.web.dto.StudentDtos;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizRepository quizRepository;
    private final SubmissionRepository submissionRepository;
    private final ProgressRecordRepository progressRecordRepository;
    private final ClassRepository classRepository;
    private final DtoMapper dtoMapper;

    public DashboardService(UserRepository userRepository, EnrollmentRepository enrollmentRepository,
            QuizRepository quizRepository, SubmissionRepository submissionRepository,
            ProgressRecordRepository progressRecordRepository, ClassRepository classRepository, DtoMapper dtoMapper) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.quizRepository = quizRepository;
        this.submissionRepository = submissionRepository;
        this.progressRecordRepository = progressRecordRepository;
        this.classRepository = classRepository;
        this.dtoMapper = dtoMapper;
    }

    @Transactional(readOnly = true)
    public StudentDtos.DashboardResponse studentDashboard(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        List<Long> classIds = enrollmentRepository.findAllByStudentId(studentId).stream()
                .map(enrollment -> enrollment.getClazz().getId())
                .toList();
        if (classIds.isEmpty()) {
            return new StudentDtos.DashboardResponse(student.getFullName(), 0, 0, List.of(),
                    new StudentDtos.StreakSummary(0, List.of()), List.of());
        }

        List<Quiz> published = quizRepository.findByClazzIdInAndStatusOrderByIdDesc(classIds, QuizStatus.PUBLISHED);
        Set<Long> publishedIds = published.stream().map(Quiz::getId).collect(java.util.stream.Collectors.toSet());
        List<Submission> submissions = submissionRepository.findByStudentIdOrderBySubmittedAtDesc(studentId)
                .stream()
                .filter(submission -> publishedIds.contains(submission.getQuiz().getId()))
                .toList();
        Set<Long> completedQuizIds = submissions.stream()
                .map(submission -> submission.getQuiz().getId())
                .collect(java.util.stream.Collectors.toSet());
        int assignedCount = (int) published.stream()
                .filter(quiz -> !completedQuizIds.contains(quiz.getId()))
                .count();

        List<StudentDtos.RecentScore> recentScores = submissions.stream()
                .limit(5)
                .map(submission -> new StudentDtos.RecentScore(
                        submission.getId(),
                        submission.getQuiz().getId(),
                        submission.getQuiz().getTitle(),
                        submission.getScore(),
                        submission.getSubmittedAt()))
                .toList();

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate windowStart = today.minusDays(6);
        List<LocalDate> activeDates = submissions.stream()
                .map(submission -> submission.getSubmittedAt().atZoneSameInstant(ZoneOffset.UTC).toLocalDate())
                .filter(date -> !date.isBefore(windowStart) && !date.isAfter(today))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        List<CommonDtos.ConceptMastery> mastery = progressRecordRepository
                .findAllByStudentIdOrderByConceptNameAsc(studentId).stream()
                .map(dtoMapper::toConceptMastery)
                .toList();

        return new StudentDtos.DashboardResponse(
                student.getFullName(),
                assignedCount,
                submissions.size(),
                recentScores,
                new StudentDtos.StreakSummary(activeDates.size(), activeDates),
                mastery);
    }

    @Transactional(readOnly = true)
    public StudentDtos.ProgressResponse studentProgress(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        List<CommonDtos.ConceptMastery> concepts = progressRecordRepository
                .findAllByStudentIdOrderByConceptNameAsc(studentId).stream()
                .map(dtoMapper::toConceptMastery)
                .toList();
        return new StudentDtos.ProgressResponse(student.getId(), student.getFullName(), concepts);
    }

    @Transactional(readOnly = true)
    public List<StudentDtos.ClassSummary> studentClasses(Long studentId) {
        return enrollmentRepository.findAllByStudentId(studentId).stream()
                .map(enrollment -> new StudentDtos.ClassSummary(
                        enrollment.getClazz().getId(), enrollment.getClazz().getName()))
                .toList();
    }
    @Transactional
    public StudentDtos.JoinClassResponse joinClass(Long studentId, String classCode) {
        if (classCode == null || classCode.isBlank()) {
            throw new BadRequestException("Class code is required.");
        }
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        String needle = classCode.trim();
        // shortcut: falls back to class name match for legacy rows without a code; remove name fallback once all classes have codes.
        ClassEntity clazz = classRepository.findFirstByCodeIgnoreCase(needle)
                .orElseGet(() -> classRepository.findAll().stream()
                        .filter(c -> c.getName() != null && c.getName().equalsIgnoreCase(needle))
                        .findFirst().orElse(null));
        if (clazz == null) throw new ResourceNotFoundException("Class not found for that code.");
        if (student.getSchool() != null && clazz.getSchool() != null
                && !student.getSchool().getId().equals(clazz.getSchool().getId())) {
            throw new BadRequestException("This class belongs to a different school.");
        }
        if (enrollmentRepository.existsByStudentIdAndClazzId(studentId, clazz.getId())) {
            throw new ConflictException("You are already enrolled in this class.");
        }
        boolean sameSubject = enrollmentRepository.findAllByStudentId(studentId).stream()
                .anyMatch(e -> e.getClazz().getName() != null
                        && e.getClazz().getName().equalsIgnoreCase(clazz.getName()));
        if (sameSubject) {
            throw new ConflictException("You are already enrolled in a class with this subject.");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setClazz(clazz);
        try {
            enrollmentRepository.saveAndFlush(enrollment);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // shortcut: relies on DB unique constraint as race backstop; safe for duplicate join clicks.
            throw new ConflictException("You are already enrolled in this class.");
        }
        return new StudentDtos.JoinClassResponse(clazz.getId(), clazz.getName(), "Joined class successfully.");
    }
}
