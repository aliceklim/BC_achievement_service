package faang.school.achievement.controller;

import faang.school.achievement.dto.BadgeProgressDto;
import faang.school.achievement.dto.EarnedBadgeDto;
import faang.school.achievement.service.AchievementService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/achievements")
public class AchievementController {
    private final AchievementService achievementService;

    /** The progress is private, so this is always about the logged-in user. */
    @GetMapping("/mine")
    public List<BadgeProgressDto> getOwnProgress(@Parameter(hidden = true) @AuthenticationPrincipal Jwt login) {
        return achievementService.getProgress(UUID.fromString(login.getSubject()));
    }

    @GetMapping("/users/{userId}")
    public List<EarnedBadgeDto> getEarnedBadges(@PathVariable UUID userId) {
        return achievementService.getEarned(userId);
    }
}
