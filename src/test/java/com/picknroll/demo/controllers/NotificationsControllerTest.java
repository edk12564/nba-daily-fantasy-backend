package com.picknroll.demo.controllers;

import com.picknroll.demo.models.dtos.NotificationOptInResponse;
import com.picknroll.demo.services.*;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jdbc.JdbcRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = NotificationsControllerTest.TestConfig.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "discord.client.id=test-client-id",
        "discord.client.secret=test-secret",
        "jwt.secret=test-secret-key-for-jwt-signing-minimum-32-characters"
})
class NotificationsControllerTest {

    private static final String TEST_TOKEN = "test-jwt-token";
    private static final String AUTH_HEADER = "Bearer " + TEST_TOKEN;
    private static final String USER = "notify-user";

    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            JdbcRepositoriesAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class
    })
    @ComponentScan(
            basePackages = {"com.picknroll.demo.controllers", "com.picknroll.demo.interceptors"},
            excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Repository.*")
    )
    static class TestConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationOptInServices notificationOptInServices;
    @MockBean
    private JwtService jwtService;
    @MockBean
    private NbaPlayerServices nbaPlayerServices;
    @MockBean
    private DailyRosterServices dailyRosterServices;
    @MockBean
    private IsLockedServices isLockedServices;
    @MockBean
    private NbaBoxScoreService nbaBoxScoreService;
    @MockBean
    private NbaScheduleService nbaScheduleService;
    @MockBean
    private DiscordPlayerGuildServices discordPlayerGuildServices;
    @MockBean
    private GachaServices gachaServices;

    @BeforeEach
    void setUp() {
        given(jwtService.isTokenValid(TEST_TOKEN)).willReturn(true);
        Claims claims = new DefaultClaims(Map.of("id", USER, "username", "notify"));
        given(jwtService.parseToken(TEST_TOKEN)).willReturn(claims);
    }

    @Test
    void getReturnsDisabledWhenNotOptedIn() throws Exception {
        given(notificationOptInServices.getStatus(USER)).willReturn(
                NotificationOptInResponse.builder().enabled(false).lastDmError(null).build());

        mockMvc.perform(get("/api/activity/notifications").header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.lastDmError").doesNotExist());
    }

    @Test
    void putEnablesAndClearsError() throws Exception {
        given(notificationOptInServices.setEnabled(USER, true)).willReturn(
                NotificationOptInResponse.builder().enabled(true).lastDmError(null).build());

        mockMvc.perform(put("/api/activity/notifications")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enabled\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(true));

        verify(notificationOptInServices).setEnabled(USER, true);
    }

    @Test
    void putWithoutBodyDefaultsToEnable() throws Exception {
        given(notificationOptInServices.setEnabled(USER, true)).willReturn(
                NotificationOptInResponse.builder().enabled(true).lastDmError(null).build());

        mockMvc.perform(put("/api/activity/notifications")
                        .header("Authorization", AUTH_HEADER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk());

        verify(notificationOptInServices).setEnabled(USER, true);
    }

    @Test
    void getWithoutAuthIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/activity/notifications"))
                .andExpect(status().isUnauthorized());
    }
}
