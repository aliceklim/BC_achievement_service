package faang.school.achievement.repository;

import faang.school.achievement.model.EarnedBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EarnedBadgeRepository extends JpaRepository<EarnedBadge, EarnedBadge.Key> {

    List<EarnedBadge> findAllByUserId(UUID userId);

    /** Returns 0 when the user already has this badge. */
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO earned_badge (user_id, badge, earned_at)
            VALUES (:userId, :badge, :earnedAt)
            ON CONFLICT DO NOTHING
            """)
    int saveOnce(UUID userId, String badge, Instant earnedAt);
}
