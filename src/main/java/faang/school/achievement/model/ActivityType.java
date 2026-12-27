package faang.school.achievement.model;

/** What other services count for each user. */
public enum ActivityType {
    POSTS_PUBLISHED,
    /** Likes and comments from other people on the user's posts. */
    POST_LIKES,
    POST_COMMENTS,
    FOLLOWERS,
    RECOMMENDATIONS,
    GOALS_COMPLETED
}
