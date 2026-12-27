package faang.school.achievement.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import faang.school.achievement.dto.ActivityTotalEvent;
import faang.school.achievement.exception.InvalidEventException;
import faang.school.achievement.model.ActivityType;
import faang.school.achievement.service.AchievementService;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ActivityTotalListenerTest {
    private final ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();
    private final AchievementService service = mock(AchievementService.class);
    private final ActivityTotalListener listener = new ActivityTotalListener(objectMapper, service);

    @Test
    void readsMessage() {
        listener.receive("""
                {"type":"FOLLOWERS","userId":"00000000-0000-0000-0000-000000000001","total":7,
                 "countedAt":"2026-12-27T10:00:00Z","somethingNew":true}""");

        verify(service).update(new ActivityTotalEvent(ActivityType.FOLLOWERS, new UUID(0L, 1L), 7L,
                Instant.parse("2026-12-27T10:00:00Z")));
    }

    @Test
    void refusesUnreadableMessages() {
        for (String message : new String[]{"", "hello", "null", "{\"type\":\"UNKNOWN\"}", "{\"userId\":\"bob\"}"}) {
            assertThatThrownBy(() -> listener.receive(message)).isInstanceOf(InvalidEventException.class);
        }
        verifyNoInteractions(service);
    }
}
