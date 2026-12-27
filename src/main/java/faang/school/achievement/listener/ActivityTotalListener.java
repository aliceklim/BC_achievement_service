package faang.school.achievement.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import faang.school.achievement.dto.ActivityTotalEvent;
import faang.school.achievement.exception.InvalidEventException;
import faang.school.achievement.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActivityTotalListener {
    private final ObjectMapper objectMapper;
    private final AchievementService achievementService;

    @KafkaListener(topics = "${achievements.topic}")
    public void receive(String message) {
        achievementService.update(read(message));
    }

    private ActivityTotalEvent read(String message) {
        ActivityTotalEvent event;
        try {
            event = objectMapper.readValue(message, ActivityTotalEvent.class);
        } catch (JsonProcessingException e) {
            throw new InvalidEventException("Unreadable event", e);
        }
        if (event == null) {
            throw new InvalidEventException("Empty event");
        }
        return event;
    }
}
