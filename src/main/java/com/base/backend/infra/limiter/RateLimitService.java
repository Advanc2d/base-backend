package com.base.backend.infra.limiter;

public interface RateLimitService {
    boolean tryConsume(Long userId);
}
