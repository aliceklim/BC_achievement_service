package faang.school.achievement.dto;

import faang.school.achievement.model.ActivityType;

import java.time.Instant;
import java.util.UUID;

/**
 * What other services send through Kafka: the total so far, not "one more".
 * So a repeated message does no harm, and the next message makes up for a lost one.
 */
public record ActivityTotalEvent(ActivityType type,
                                 UUID userId,
                                 Long total,
                                 Instant countedAt) {
}
