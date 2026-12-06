package ph.aralytics.backend.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import ph.aralytics.backend.domain.Question;
import ph.aralytics.backend.domain.Quiz;
import ph.aralytics.backend.domain.QuizStatus;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCreatedByIdOrderByIdDesc(Long teacherId);

    List<Quiz> findByCreatedByIdAndStatusOrderByIdDesc(Long teacherId, QuizStatus status);

    List<Quiz> findByClazzIdInAndStatusOrderByIdDesc(Collection<Long> classIds, QuizStatus status);

    @Query("select distinct q from Quiz q left join fetch q.questions where q.clazz.id in :classIds and q.status = :status order by q.id desc")
    List<Quiz> findWithQuestionsByClazzIdInAndStatus(@Param("classIds") Collection<Long> classIds, @Param("status") QuizStatus status);

    @Query("select distinct q from Quiz q left join fetch q.questions where q.id = :id")
    Optional<Quiz> findWithQuestionsById(@Param("id") Long id);

    @Query("select distinct qu from Question qu left join fetch qu.concepts qc left join fetch qc.concept where qu.quiz.id in :quizIds")
    List<Question> findQuestionsWithConceptsByQuizIdIn(@Param("quizIds") Collection<Long> quizIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from Quiz q where q.id = :id")
    Optional<Quiz> findByIdForUpdate(@Param("id") Long id);
}
