package ph.aralytics.backend.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ph.aralytics.backend.domain.Notification;
import ph.aralytics.backend.domain.Quiz;
import ph.aralytics.backend.domain.QuizStatus;
import ph.aralytics.backend.domain.Submission;
import ph.aralytics.backend.domain.User;
import ph.aralytics.backend.repository.EnrollmentRepository;
import ph.aralytics.backend.repository.NotificationRepository;
import ph.aralytics.backend.repository.SubmissionRepository;
import ph.aralytics.backend.web.dto.CommonDtos;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;

    public NotificationService(NotificationRepository notificationRepository,
            EnrollmentRepository enrollmentRepository, SubmissionRepository submissionRepository) {
        this.notificationRepository = notificationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional
    public void assignmentPublished(Quiz quiz) {
        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            return;
        }
        List<User> students = enrollmentRepository.findAllByClazzId(quiz.getClazz().getId()).stream()
                .map(enrollment -> enrollment.getStudent())
                .toList();
        if (students.isEmpty()) {
            return;
        }
        Set<Long> notified = new HashSet<>(notificationRepository.findUserIdsByQuizIdAndUserIdIn(
                quiz.getId(), students.stream().map(User::getId).toList()));
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        String due = quiz.getDueDate() == null ? "" : " Due " + quiz.getDueDate().toLocalDate() + ".";
        String message = "New activity \"" + quiz.getTitle() + "\" in " + quiz.getClazz().getName() + "." + due;
        List<Notification> notifications = students.stream()
                .filter(student -> !notified.contains(student.getId()))
                .map(student -> notification(student, quiz.getId(), message, now))
                .toList();
        if (!notifications.isEmpty()) {
            notificationRepository.saveAll(notifications);
        }
    }

    @Transactional
    public void submissionReceived(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId).orElse(null);
        if (submission == null) {
            return;
        }
        User teacher = submission.getQuiz().getCreatedBy();
        if (teacher == null) {
            return;
        }
        String message = submission.getStudent().getFullName() + " submitted \""
                + submission.getQuiz().getTitle() + "\" with a score of "
                + submission.getScore().stripTrailingZeros().toPlainString() + "%.";
        notificationRepository.save(notification(teacher, null, message, OffsetDateTime.now(ZoneOffset.UTC)));
    }

    @Transactional
    public void batchNudge(List<User> students, String message) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<Notification> notifications = students.stream()
                .map(student -> {
                    Notification item = notification(student, null, message, now);
                    item.setType("NUDGE");
                    return item;
                })
                .toList();
        notificationRepository.saveAll(notifications);
    }

    @Transactional(readOnly = true)
    public List<CommonDtos.NotificationView> listFor(Long userId) {
        return notificationRepository.findAllByUserIdOrderByScheduledAtDesc(userId, PageRequest.of(0, 50)).stream()
                .map(item -> new CommonDtos.NotificationView(
                        item.getId(),
                        item.getMessage(),
                        item.isRead(),
                        item.getScheduledAt(),
                        item.getSentAt()))
                .toList();
    }

    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllReadByUserId(userId);
    }

    private Notification notification(User user, Long quizId, String message, OffsetDateTime now) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setQuizId(quizId);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setScheduledAt(now);
        notification.setSentAt(now);
        return notification;
    }
}
