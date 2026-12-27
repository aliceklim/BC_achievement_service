package faang.school.achievement.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/** The latest known total, for example "Bob has 7 followers". */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@IdClass(ActivityTotal.Key.class)
@Table(name = "activity_total")
public class ActivityTotal {
    @Id
    private UUID userId;

    @Id
    @Enumerated(EnumType.STRING)
    private ActivityType type;

    private long total;

    private Instant countedAt;

    @Data
    public static class Key implements Serializable {
        private UUID userId;
        private ActivityType type;
    }
}
