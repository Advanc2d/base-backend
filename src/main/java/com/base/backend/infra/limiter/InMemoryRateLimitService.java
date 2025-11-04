
package com.base.backend.infra.limiter;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@ConditionalOnProperty(name = "app.rate-limit..type", havingValue = "in-memory", matchIfMissing = true)
public class InMemoryRateLimitService implements RateLimitService {

    private final long limit;
    private final long windowMs;
    private final Map<Long, Window> userWindows = new ConcurrentHashMap<>();

    public InMemoryRateLimitService(
            @Value("${app.rate-limit..limit.count:10}") long limit,
            @Value("${app.rate-limit..limit.windowMs:1000}") long windowMs
    ) {
        this.limit = limit;
        this.windowMs = windowMs;
    }

    @Override
    public boolean tryConsume(Long userId) {
        long now = Instant.now().toEpochMilli();
        Window window = userWindows.computeIfAbsent(userId, id -> new Window(now, 0L));
        synchronized (window) {
            if (now - window.windowStartMs >= windowMs) {
                window.windowStartMs = now;
                window.count = 1;
                return true;
            } else if (window.count < limit) {
                window.count++;
                return true;
            } else {
                return false;
            }
        }
    }

    static class Window {
        volatile long windowStartMs;
        long count;
        Window(long windowStartMs, long count) {
            this.windowStartMs = windowStartMs;
            this.count = count;
        }
    }
}