package faang.school.achievement.service;

import faang.school.achievement.dto.ActivityTotalEvent;
import faang.school.achievement.dto.BadgeProgressDto;
import faang.school.achievement.dto.EarnedBadgeDto;
import faang.school.achievement.exception.InvalidEventException;
import faang.school.achievement.model.ActivityTotal;
import faang.school.achievement.model.ActivityType;
import faang.school.achievement.model.Badge;
import faang.school.achievement.model.EarnedBadge;
import faang.school.achievement.repository.ActivityTotalRepository;
import faang.school.achievement.repository.EarnedBadgeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AchievementService {
    private final ActivityTotalRepository totalRepository;
    private final EarnedBadgeRepository badgeRepository;
    private final BadgeNotifier notifier;

    /** Badges are never taken away, even when the total goes down again. */
    @Transactional
    public void update(ActivityTotalEvent event) {
        validate(event);
        totalRepository.saveNewest(event.userId(), event.type().name(), event.total(), event.countedAt());
        for (Badge badge : Badge.reachedWith(event.type(), event.total())) {
            boolean isNew = badgeRepository.saveOnce(event.userId(), badge.name(), event.countedAt()) > 0;
            if (isNew) {
                log.info("User {} earned the badge {}", event.userId(), badge);
                notifier.tell(event.userId(), badge);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<EarnedBadgeDto> getEarned(UUID userId) {
        return badgeRepository.findAllByUserId(userId).stream()
                .sorted(Comparator.comparing(EarnedBadge::getBadge))
                .map(earned -> new EarnedBadgeDto(earned.getBadge(), earned.getBadge().getTitle(),
                        earned.getBadge().getDescription(), earned.getEarnedAt()))
                .toList();
    }

    /** All badges, also the ones the user does not have yet. */
    @Transactional(readOnly = true)
    public List<BadgeProgressDto> getProgress(UUID userId) {
        Map<ActivityType, Long> totals = totalRepository.findAllByUserId(userId).stream()
                .collect(Collectors.toMap(ActivityTotal::getType, ActivityTotal::getTotal));
        Map<Badge, Instant> earned = badgeRepository.findAllByUserId(userId).stream()
                .collect(Collectors.toMap(EarnedBadge::getBadge, EarnedBadge::getEarnedAt));
        return Arrays.stream(Badge.values())
                .map(badge -> new BadgeProgressDto(badge, badge.getTitle(), badge.getDescription(),
                        totals.getOrDefault(badge.getActivity(), 0L), badge.getGoal(), earned.get(badge)))
                .toList();
    }

    private static void validate(ActivityTotalEvent event) {
        if (event.type() == null || event.userId() == null || event.countedAt() == null
                || event.total() == null || event.total() < 0) {
            throw new InvalidEventException("Incomplete event: " + event);
        }
    }
}
