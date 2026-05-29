package org.zajry.farm_cultivation_common.interceptor;

import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.zajry.farm_cultivation_common.annotation.RequiresPermissions;
import org.zajry.farm_cultivation_common.utils.JwtUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

public class PermissionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或登录已过期\"}");
            return false;
        }

        String token = authHeader.substring(7).trim();
        if (!JwtUtils.validateToken(token)) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(401);
            response.getWriter().write("{\"code\":401,\"msg\":\"登录状态无效，请重新登录\"}");
            return false;
        }

        Long userId = JwtUtils.getUserIdFromToken(token);
        request.setAttribute("userId", userId);

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();

            RequiresPermissions annotation = method.getAnnotation(RequiresPermissions.class);
            if (annotation == null) {
                annotation = handlerMethod.getBeanType().getAnnotation(RequiresPermissions.class);
            }

            if (annotation != null) {
                return true;
            }
        }
        return true;
    }
}
