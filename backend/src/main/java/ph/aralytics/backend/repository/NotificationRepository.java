package ph.aralytics.backend.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ph.aralytics.backend.domain.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findAllByUserIdOrderByScheduledAtDesc(Long userId, Pageable pageable);

    @Query("select n.user.id from Notification n where n.quizId = :quizId and n.user.id in :userIds")
    List<Long> findUserIdsByQuizIdAndUserIdIn(@Param("quizId") Long quizId, @Param("userIds") Collection<Long> userIds);

    @Modifying
    @Query("update Notification n set n.isRead = true where n.user.id = :userId and n.isRead = false")
    void markAllReadByUserId(@Param("userId") Long userId);
}
