package ph.aralytics.backend.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import ph.aralytics.backend.domain.ActivationKey;
import ph.aralytics.backend.domain.Role;

public interface ActivationKeyRepository extends JpaRepository<ActivationKey, Long> {

    boolean existsByAccessKeyAndSchoolIdAndRoleAndExpiresAtAfter(
            String accessKey, Long schoolId, Role role, OffsetDateTime expiresAt);

    Optional<ActivationKey> findFirstByAccessKeyAndSchoolIdAndRoleAndExpiresAtAfter(
            String accessKey, Long schoolId, Role role, OffsetDateTime expiresAt);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from ActivationKey k where k.accessKey = :accessKey "
            + "and k.schoolId = :schoolId and k.role = :role and k.expiresAt > :now")
    List<ActivationKey> findAvailableForUpdate(@Param("accessKey") String accessKey,
            @Param("schoolId") Long schoolId, @Param("role") Role role, @Param("now") OffsetDateTime now);
}
