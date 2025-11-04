package com.base.backend.infra.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 메서드 레벨에서 @RequireAdmin 체크
        RequireAdmin methodAnnotation = handlerMethod.getMethodAnnotation(RequireAdmin.class);

        // 클래스 레벨에서 @RequireAdmin 체크
        RequireAdmin classAnnotation = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);

        // 둘 다 없으면 통과
        if (methodAnnotation == null && classAnnotation == null) {
            return true;
        }

        /*
            TODO::관리자 체크 로직
        */
        HttpSession session = request.getSession(false);
        String adminId = session != null ? (String) session.getAttribute("admin") : null;
        if (adminId == null) {
            response.sendRedirect("/admin/view/login");
            return false;
        }

        return true;
    }
}
