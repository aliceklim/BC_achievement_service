package faang.school.achievement.dto;

import faang.school.achievement.model.Badge;

import java.time.Instant;

/** Without earnedAt, the user does not have the badge yet. */
public record BadgeProgressDto(Badge badge,
                               String title,
                               String description,
                               long total,
                               long goal,
                               Instant earnedAt) {
}
