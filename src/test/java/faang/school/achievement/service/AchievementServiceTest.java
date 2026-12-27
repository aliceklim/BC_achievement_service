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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AchievementServiceTest {
    private static final UUID ALICE = new UUID(0L, 1L);
    private static final Instant NOW = Instant.parse("2026-12-27T10:00:00Z");

    @Mock
    private ActivityTotalRepository totalRepository;
    @Mock
    private EarnedBadgeRepository badgeRepository;
    @Mock
    private BadgeNotifier notifier;
    @InjectMocks
    private AchievementService service;

    @Test
    void savesTotalWithoutBadgeBelowTheGoal() {
        service.update(new ActivityTotalEvent(ActivityType.FOLLOWERS, ALICE, 9L, NOW));

        verify(totalRepository).saveNewest(ALICE, "FOLLOWERS", 9, NOW);
        verifyNoInteractions(badgeRepository);
    }

    @Test
    void givesEveryBadgeThatIsReached() {
        service.update(new ActivityTotalEvent(ActivityType.POSTS_PUBLISHED, ALICE, 12L, NOW));

        verify(badgeRepository).saveOnce(ALICE, "FIRST_WORDS", NOW);
        verify(badgeRepository).saveOnce(ALICE, "STORYTELLER", NOW);
        verifyNoMoreInteractions(badgeRepository);
    }

    @Test
    void tellsOnlyAboutNewBadges() {
        when(badgeRepository.saveOnce(ALICE, "FIRST_WORDS", NOW)).thenReturn(0);
        when(badgeRepository.saveOnce(ALICE, "STORYTELLER", NOW)).thenReturn(1);

        service.update(new ActivityTotalEvent(ActivityType.POSTS_PUBLISHED, ALICE, 10L, NOW));

        verify(notifier).tell(ALICE, Badge.STORYTELLER);
        verifyNoMoreInteractions(notifier);
    }

    @Test
    void everyActivityHasABadgeAtItsGoal() {
        for (Badge badge : Badge.values()) {
            assertThat(Badge.reachedWith(badge.getActivity(), badge.getGoal())).contains(badge);
            assertThat(Badge.reachedWith(badge.getActivity(), badge.getGoal() - 1)).doesNotContain(badge);
        }
        assertThat(Badge.values()).extracting(Badge::getActivity).contains(ActivityType.values());
    }

    @Test
    void refusesIncompleteEvents() {
        assertRefused(new ActivityTotalEvent(null, ALICE, 1L, NOW));
        assertRefused(new ActivityTotalEvent(ActivityType.FOLLOWERS, null, 1L, NOW));
        assertRefused(new ActivityTotalEvent(ActivityType.FOLLOWERS, ALICE, null, NOW));
        assertRefused(new ActivityTotalEvent(ActivityType.FOLLOWERS, ALICE, -1L, NOW));
        assertRefused(new ActivityTotalEvent(ActivityType.FOLLOWERS, ALICE, 1L, null));
    }

    @Test
    void showsEarnedBadgesInFixedOrder() {
        when(badgeRepository.findAllByUserId(ALICE)).thenReturn(List.of(
                new EarnedBadge(ALICE, Badge.WELL_CONNECTED, NOW), new EarnedBadge(ALICE, Badge.FIRST_WORDS, NOW)));

        assertThat(service.getEarned(ALICE)).extracting(EarnedBadgeDto::title)
                .containsExactly("First Words", "Well Connected");
        verifyNoInteractions(totalRepository);
    }

    @Test
    void showsProgressOfAllBadges() {
        when(totalRepository.findAllByUserId(ALICE))
                .thenReturn(List.of(new ActivityTotal(ALICE, ActivityType.POSTS_PUBLISHED, 4, NOW)));
        when(badgeRepository.findAllByUserId(ALICE))
                .thenReturn(List.of(new EarnedBadge(ALICE, Badge.FIRST_WORDS, NOW)));

        List<BadgeProgressDto> progress = service.getProgress(ALICE);

        assertThat(progress).extracting(BadgeProgressDto::badge).containsExactly(Badge.values());
        assertThat(progress).contains(
                new BadgeProgressDto(Badge.FIRST_WORDS, "First Words", "Published the first post", 4, 1, NOW),
                new BadgeProgressDto(Badge.STORYTELLER, "Storyteller", "Published 10 posts", 4, 10, null),
                new BadgeProgressDto(Badge.WELL_CONNECTED, "Well Connected", "Has 10 followers", 0, 10, null));
    }

    private void assertRefused(ActivityTotalEvent event) {
        assertThatThrownBy(() -> service.update(event)).isInstanceOf(InvalidEventException.class);
        verifyNoInteractions(totalRepository, badgeRepository);
    }
}
