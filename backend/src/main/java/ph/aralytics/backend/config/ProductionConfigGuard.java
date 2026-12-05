package ph.aralytics.backend.config;

import java.util.Arrays;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class ProductionConfigGuard {

    static final String DEV_DEFAULT_SECRET = "dev-only-secret-change-me-in-production-please-0123456789";

    private final AralyticsProperties properties;
    private final Environment environment;

    public ProductionConfigGuard(AralyticsProperties properties, Environment environment) {
        this.properties = properties;
        this.environment = environment;
    }

    @PostConstruct
    void validate() {
        boolean prod = Arrays.stream(environment.getActiveProfiles())
                .anyMatch(profile -> "prod".equalsIgnoreCase(profile) || "production".equalsIgnoreCase(profile));
        boolean seed = Arrays.stream(environment.getActiveProfiles())
                .anyMatch(profile -> "seed".equalsIgnoreCase(profile));
        if (prod && seed) {
            throw new IllegalStateException("The seed profile must not run with the prod profile.");
        }
        if (!prod) {
            return;
        }
        String secret = properties.jwt() == null ? null : properties.jwt().secret();
        if (secret == null || secret.isBlank() || DEV_DEFAULT_SECRET.equals(secret)) {
            throw new IllegalStateException(
                    "JWT_SECRET must be set to a strong secret when running with the prod profile.");
        }
    }
}
