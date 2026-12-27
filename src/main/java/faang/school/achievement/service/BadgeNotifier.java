package faang.school.achievement.service;

import faang.school.achievement.dto.BadgeEarnedNotification;
import faang.school.achievement.model.Badge;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BadgeNotifier {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public BadgeNotifier(KafkaTemplate<String, Object> kafkaTemplate, @Value("${notifications.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * Waits until Kafka has the message. When that fails, the badge is not saved either and both are tried again,
     * so no notification gets lost. A repeated one does no harm: notification_service saves it once.
     */
    public void tell(UUID userId, Badge badge) {
        kafkaTemplate.send(topic, new BadgeEarnedNotification(userId, badge)).join();
    }
}
