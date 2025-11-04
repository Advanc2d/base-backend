package com.base.backend.application.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerRateLimitTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("1초 내 10회까지는 성공, 11번째는 429 Too Many Requests")
    void rateLimitTest() throws Exception {

        Long fromUserId = 102L;

        for (int i = 1; i <= 10; i++) {
            ResultActions resultActions = mockMvc.perform(post("/api/friends/request")
                            .header("X-user-Id", fromUserId) //
                            .param("toUserId", String.valueOf(i))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            // resultActions의 응답 내용을 출력 디버깅용
            String responseContent = resultActions.andReturn().getResponse().getContentAsString();
            System.out.println("Response " + (i + 1) + ": " + responseContent);
        }

        // 11번째 요청은 429
        ResultActions resultActions = mockMvc.perform(post("/api/friends/request")
                        .header("X-user-Id", fromUserId)
                        .param("toUserId", String.valueOf(11))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isTooManyRequests());

        String responseContent = resultActions.andReturn().getResponse().getContentAsString();
        System.out.println("Response 11 : " + responseContent);
    }
}
