package ph.aralytics.backend.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import ph.aralytics.backend.domain.Quiz;
import ph.aralytics.backend.domain.QuizStatus;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCreatedByIdOrderByIdDesc(Long teacherId);

    List<Quiz> findByCreatedByIdAndStatusOrderByIdDesc(Long teacherId, QuizStatus status);

    List<Quiz> findByClazzIdInAndStatusOrderByIdDesc(Collection<Long> classIds, QuizStatus status);

    List<Quiz> findByClazzIdAndStatusOrderByIdDesc(Long classId, QuizStatus status);

    long countByClazzIdInAndStatus(Collection<Long> classIds, QuizStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Quiz q where q.id = :id")
    Optional<Quiz> findByIdForUpdate(@Param("id") Long id);
}
