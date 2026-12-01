package ph.aralytics.backend.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import ph.aralytics.backend.domain.User;
import ph.aralytics.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final JwtDenylist denylist;
    private final UserRepository userRepository;

    public JwtFilter(JwtService jwtService, JwtDenylist denylist, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.denylist = denylist;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            try {
                Claims claims = jwtService.parse(token);
                if (!denylist.isRevoked(claims.getId())
                        && SecurityContextHolder.getContext().getAuthentication() == null) {
                    AuthenticatedPrincipal principal = jwtService.toPrincipal(claims);
                    User user = userRepository.findById(principal.userId()).orElse(null);
                    if (user == null || user.getTokenVersion() != jwtService.tokenVersion(claims)) {
                        throw new IllegalArgumentException("Stale token version.");
                    }
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    principal,
                                    null,
                                    java.util.List.of(new SimpleGrantedAuthority(
                                            "ROLE_" + principal.role().name())));
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception ignored) {
                // Invalid/expired token: leave the context unauthenticated. The entry point
                // returns a JSON 401 for protected endpoints.
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
