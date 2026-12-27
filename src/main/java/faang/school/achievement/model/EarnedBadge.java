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

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@IdClass(EarnedBadge.Key.class)
@Table(name = "earned_badge")
public class EarnedBadge {
    @Id
    private UUID userId;

    @Id
    @Enumerated(EnumType.STRING)
    private Badge badge;

    private Instant earnedAt;

    @Data
    public static class Key implements Serializable {
        private UUID userId;
        private Badge badge;
    }
}
