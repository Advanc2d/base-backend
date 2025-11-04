package com.base.backend.infra.aspect;

import com.base.backend.global.error.ErrorCode;
import com.base.backend.global.exception.CustomException;
import com.base.backend.global.exception.RateLimitExceededException;
import com.base.backend.infra.limiter.RateLimitService;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private static final String USER_ID_HEADER = "X-user-Id";
    private static final String INVALID_USER_ID_MSG = "유효하지 않은 사용자 ID";
    private static final String RATE_LIMIT_EXCEEDED_MSG = "요청 제한을 초과했습니다.";

    private final RateLimitService rateLimitService;

    @Around("@annotation(limiter.infra.com.base.backend.RateLimited)")
    public Object checkRateLimit(ProceedingJoinPoint joinPoint) throws Throwable {

        Long userId = extractUserId();
        if (!rateLimitService.tryConsume(userId)) {
            throw new RateLimitExceededException(RATE_LIMIT_EXCEEDED_MSG);
        }

        return joinPoint.proceed();
    }

    private Long extractUserId() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String xUserId = request.getHeader(USER_ID_HEADER);

        if (StringUtils.isBlank(xUserId)) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER, INVALID_USER_ID_MSG);
        }

        try {
            return Long.valueOf(xUserId);
        }
        catch (NumberFormatException e) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER, INVALID_USER_ID_MSG);
        }
    }
}
