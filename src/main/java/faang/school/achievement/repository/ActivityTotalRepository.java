package faang.school.achievement.repository;

import faang.school.achievement.model.ActivityTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ActivityTotalRepository extends JpaRepository<ActivityTotal, ActivityTotal.Key> {

    List<ActivityTotal> findAllByUserId(UUID userId);

    /** Keeps the newest total, because messages can arrive in a different order. */
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO activity_total (user_id, type, total, counted_at)
            VALUES (:userId, :type, :total, :countedAt)
            ON CONFLICT (user_id, type) DO UPDATE
            SET total = EXCLUDED.total, counted_at = EXCLUDED.counted_at
            WHERE activity_total.counted_at < EXCLUDED.counted_at
            """)
    int saveNewest(UUID userId, String type, long total, Instant countedAt);
}
