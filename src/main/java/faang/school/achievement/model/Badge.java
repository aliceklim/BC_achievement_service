package faang.school.achievement.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

/** All badges, in the order the app shows them. The names are saved in the database, so do not rename them. */
@Getter
@RequiredArgsConstructor
public enum Badge {
    FIRST_WORDS("First Words", "Published the first post", ActivityType.POSTS_PUBLISHED, 1),
    STORYTELLER("Storyteller", "Published 10 posts", ActivityType.POSTS_PUBLISHED, 10),
    CROWD_FAVORITE("Crowd Favorite", "Got 10 likes on posts", ActivityType.POST_LIKES, 10),
    CONVERSATION_STARTER("Conversation Starter", "Got 10 comments on posts", ActivityType.POST_COMMENTS, 10),
    WELL_CONNECTED("Well Connected", "Has 10 followers", ActivityType.FOLLOWERS, 10),
    SUCH_A_SWEETHEART("Such a Sweetheart", "Got 3 recommendations", ActivityType.RECOMMENDATIONS, 3),
    GOAL_GETTER("Goal Getter", "Completed 5 goals", ActivityType.GOALS_COMPLETED, 5);

    private final String title;
    private final String description;
    private final ActivityType activity;
    private final long goal;

    public static List<Badge> reachedWith(ActivityType activity, long total) {
        return Arrays.stream(values())
                .filter(badge -> badge.activity == activity && total >= badge.goal)
                .toList();
    }
}
