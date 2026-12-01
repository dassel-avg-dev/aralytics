package ph.aralytics.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import ph.aralytics.backend.domain.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findBySubmissionId(Long submissionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Feedback f where f.submission.id = :submissionId")
    Optional<Feedback> findBySubmissionIdForUpdate(@Param("submissionId") Long submissionId);

    Optional<Feedback> findBySubmissionIdAndStudentId(Long submissionId, Long studentId);

    List<Feedback> findAllByStudentIdOrderByGeneratedAtDesc(Long studentId);
}
