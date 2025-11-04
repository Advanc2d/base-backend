package com.base.backend.infra.limiter;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = RateLimitServiceTest.RateLimitTestConfig.class)
public class RateLimitServiceTest {

    @Value("${app.rate-limit..limit.count:10}")
    long limit;
    @Value("${app.rate-limit..limit.windowMs:1000}")
    long windowMs;

    @Resource
    private RateLimitService rateLimitService;

    @Test
    void 요청_초과_테스트() {
        Long userId = 1L;

        // 10번까지는 true
        for (int i = 0; i < limit; i++) {
            assertThat(rateLimitService.tryConsume(userId)).isTrue();
        }

        // 11번째는 false
        assertThat(rateLimitService.tryConsume(userId)).isFalse();

        // 12번째는 True로 바뀌도록 기간 대기
        try {
            Thread.sleep(windowMs); // 윈도우 기간 대기
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // 12번째는 True
        assertThat(rateLimitService.tryConsume(userId)).isTrue();
    }

    @Configuration
    static class RateLimitTestConfig {
        @Bean
        public RateLimitService rateLimitService(
                @Value("${app.rate-limit..limit.count:10}") int limit,
                @Value("${app.rate-limit..limit.windowMs:1000}") long windowMs
        ) {
            return new InMemoryRateLimitService(limit, windowMs);
        }
    }
}
