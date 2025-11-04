package com.base.backend.infra.limiter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.rate-limit..type", havingValue = "redis")
public class RedisRateLimitService implements RateLimitService {

	private final long limit;
	private final long windowMs;

	public RedisRateLimitService(
			@Value("${app.rate-limit..limit.count:10}") long limit,
			@Value("${app.rate-limit..limit.windowMs:1000}") long windowMs
	) {
		this.limit = limit;
		this.windowMs = windowMs;
	}

	@Override
	public boolean tryConsume(Long userId) {
//		Long count = redisTemplate.opsForValue().increment(key);
//		if (count == 1) {
//			redisTemplate.expire(key, windowMs, TimeUnit.MILLISECONDS);
//		}
//		return count != null && count <= limit;
        return false;
	}
}