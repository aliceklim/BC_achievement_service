package faang.school.achievement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import faang.school.achievement.model.Badge;

import java.time.Instant;
import java.util.UUID;

/** Tells notification_service that the receiver should hear about a new badge. */
public record BadgeEarnedNotification(String type,
                                      UUID receiverId,
                                      String badgeTitle,
                                      @JsonFormat(shape = JsonFormat.Shape.STRING) Instant createdAt) {

    public BadgeEarnedNotification(UUID receiverId, Badge badge) {
        this("BADGE_EARNED", receiverId, badge.getTitle(), Instant.now());
    }
}
