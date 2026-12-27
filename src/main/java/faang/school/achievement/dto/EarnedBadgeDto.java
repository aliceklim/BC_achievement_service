package faang.school.achievement.dto;

import faang.school.achievement.model.Badge;

import java.time.Instant;

public record EarnedBadgeDto(Badge badge,
                             String title,
                             String description,
                             Instant earnedAt) {
}
