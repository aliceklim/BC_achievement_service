package faang.school.achievement.controller;

import faang.school.achievement.config.SecurityConfig;
import faang.school.achievement.service.AchievementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AchievementController.class)
@Import(SecurityConfig.class)
class AchievementSecurityTest {
    private static final UUID ALICE = new UUID(0L, 1L);
    private static final UUID BOB = new UUID(0L, 2L);
    private static final String ADDRESS = "/api/v1/achievements";

    @Autowired
    private MockMvc mvc;
    @MockBean
    private AchievementService service;
    @MockBean
    private JwtDecoder decoder;

    @Test
    void refusesRequestsWithoutToken() throws Exception {
        mvc.perform(get(ADDRESS + "/mine").header("x-user-id", ALICE)).andExpect(status().isUnauthorized());
        mvc.perform(get(ADDRESS + "/users/" + ALICE)).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void showsProgressOnlyOfTheLoggedInUser() throws Exception {
        String token = token("default");
        mvc.perform(get(ADDRESS + "/mine").header(HttpHeaders.AUTHORIZATION, token)
                .header("x-user-id", BOB).param("userId", BOB.toString())).andExpect(status().isOk());
        mvc.perform(get(ADDRESS + "/users/" + BOB).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk());

        verify(service).getProgress(ALICE);
        verify(service).getEarned(BOB);
        verifyNoMoreInteractions(service);
    }

    @Test
    void refusesEverythingElse() throws Exception {
        mvc.perform(get(ADDRESS + "/mine").header(HttpHeaders.AUTHORIZATION, token("service")))
                .andExpect(status().isForbidden());
        String token = token("default");
        mvc.perform(get(ADDRESS).header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isForbidden());
        mvc.perform(post(ADDRESS + "/mine").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
        mvc.perform(get(ADDRESS + "/users/7").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    private String token(String role) {
        when(decoder.decode("good")).thenReturn(Jwt.withTokenValue("good").header("alg", "RS256")
                .subject(ALICE.toString()).claim("realm_access", Map.of("roles", List.of(role))).build());
        return "Bearer good";
    }
}
