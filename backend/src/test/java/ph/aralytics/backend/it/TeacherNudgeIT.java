package ph.aralytics.backend.it;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;

import ph.aralytics.backend.domain.Notification;
import ph.aralytics.backend.domain.Role;
import ph.aralytics.backend.domain.User;
import ph.aralytics.backend.domain.UserStatus;
import ph.aralytics.backend.repository.NotificationRepository;
import ph.aralytics.backend.repository.UserRepository;
import ph.aralytics.backend.support.AbstractApiIT;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class TeacherNudgeIT extends AbstractApiIT {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void batchNudgeCreatesNotificationVisibleToOwnedStudent() throws Exception {
        String teacherToken = login("maria.santos@university.edu.ph", "teacher123");
        String studentToken = login("miguel@school.edu.ph", "student123");
        long studentId = userRepository.findByEmailIgnoreCase("miguel@school.edu.ph").orElseThrow().getId();
        String message = "Review range() before the quiz tomorrow!";

        mockMvc.perform(post("/api/teacher/students/batch-nudge")
                .header(HttpHeaders.AUTHORIZATION, bearer(teacherToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("message", message, "studentIds", List.of(studentId)))))
                .andExpect(status().isOk());

        List<Notification> created = notificationRepository.findAllByUserIdOrderByScheduledAtDesc(studentId, org.springframework.data.domain.PageRequest.of(0, 50))
                .stream()
                .filter(item -> message.equals(item.getMessage()))
                .toList();
        assertThat(created).hasSize(1);
        assertThat(created.get(0).getType()).isEqualTo("NUDGE");
        assertThat(created.get(0).isRead()).isFalse();

        MvcResult result = mockMvc.perform(get("/api/student/notifications")
                .header(HttpHeaders.AUTHORIZATION, bearer(studentToken)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode notifications = body(result);
        assertThat(notifications.toString()).contains(message);
    }

    @Test
    void batchNudgeRejectsStudentOutsideTeacherClasses() throws Exception {
        String teacherToken = login("maria.santos@university.edu.ph", "teacher123");
        User foreign = new User();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        foreign.setUsername("foreign-" + suffix);
        foreign.setEmail(uniqueEmail("foreign"));
        foreign.setFullName("Foreign Learner");
        foreign.setPasswordHash("unused");
        foreign.setRole(Role.STUDENT);
        foreign.setStatus(UserStatus.ACTIVE);
        foreign.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        foreign.setTokenVersion(0);
        long foreignId = userRepository.saveAndFlush(foreign).getId();

        mockMvc.perform(post("/api/teacher/students/batch-nudge")
                .header(HttpHeaders.AUTHORIZATION, bearer(teacherToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "message", "This should not be delivered",
                        "studentIds", List.of(foreignId)))))
                .andExpect(status().isForbidden());

        assertThat(notificationRepository.findAllByUserIdOrderByScheduledAtDesc(foreignId, org.springframework.data.domain.PageRequest.of(0, 50))).isEmpty();
    }

    @Test
    void batchNudgeRejectsOversizedStudentList() throws Exception {
        String teacherToken = login("maria.santos@university.edu.ph", "teacher123");
        List<Long> tooManyIds = new java.util.ArrayList<>();
        for (long id = 1; id <= 501; id++) {
            tooManyIds.add(id);
        }

        mockMvc.perform(post("/api/teacher/students/batch-nudge")
                .header(HttpHeaders.AUTHORIZATION, bearer(teacherToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "message", "Too many students",
                        "studentIds", tooManyIds))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void batchNudgeRollsBackWhenAnyStudentIsForeign() throws Exception {
        String teacherToken = login("maria.santos@university.edu.ph", "teacher123");
        long ownedId = userRepository.findByEmailIgnoreCase("miguel@school.edu.ph").orElseThrow().getId();
        User foreign = new User();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        foreign.setUsername("mixed-" + suffix);
        foreign.setEmail(uniqueEmail("mixed-foreign"));
        foreign.setFullName("Mixed Foreign Learner");
        foreign.setPasswordHash("unused");
        foreign.setRole(Role.STUDENT);
        foreign.setStatus(UserStatus.ACTIVE);
        foreign.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        foreign.setTokenVersion(0);
        long foreignId = userRepository.saveAndFlush(foreign).getId();
        String message = "Mixed rollback " + suffix;
        long before = notificationRepository.findAllByUserIdOrderByScheduledAtDesc(ownedId, org.springframework.data.domain.PageRequest.of(0, 50)).stream()
                .filter(item -> message.equals(item.getMessage()))
                .count();

        mockMvc.perform(post("/api/teacher/students/batch-nudge")
                .header(HttpHeaders.AUTHORIZATION, bearer(teacherToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "message", message,
                        "studentIds", List.of(ownedId, foreignId)))))
                .andExpect(status().isForbidden());

        long after = notificationRepository.findAllByUserIdOrderByScheduledAtDesc(ownedId, org.springframework.data.domain.PageRequest.of(0, 50)).stream()
                .filter(item -> message.equals(item.getMessage()))
                .count();
        assertThat(after).isEqualTo(before);
        assertThat(notificationRepository.findAllByUserIdOrderByScheduledAtDesc(foreignId, org.springframework.data.domain.PageRequest.of(0, 50))).isEmpty();
    }
}
