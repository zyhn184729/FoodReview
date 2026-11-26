package com.cumt.foodreview.config;

import com.cumt.foodreview.common.BusinessException;
import com.cumt.foodreview.common.UserContext;
import com.cumt.foodreview.entity.User;
import com.cumt.foodreview.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        UserContext.Principal tokenPrincipal = jwtUtil.parse(resolveToken(request));
        boolean adminRequired = AnnotatedElementUtils.hasAnnotation(handlerMethod.getMethod(), AdminRequired.class)
                || AnnotatedElementUtils.hasAnnotation(handlerMethod.getBeanType(), AdminRequired.class);
        boolean loginRequired = adminRequired
                || AnnotatedElementUtils.hasAnnotation(handlerMethod.getMethod(), LoginRequired.class)
                || AnnotatedElementUtils.hasAnnotation(handlerMethod.getBeanType(), LoginRequired.class);

        if (!loginRequired) {
            if (tokenPrincipal != null) {
                UserContext.set(tokenPrincipal);
            }
            return true;
        }

        if (tokenPrincipal == null) {
            throw BusinessException.unauthorized("登录状态已失效，请重新登录");
        }

        User user = userMapper.findById(tokenPrincipal.uid());
        if (user == null || !"NORMAL".equals(user.getStatus())) {
            throw BusinessException.unauthorized("账号已注销或不可用，请重新登录");
        }
        if (adminRequired && !"ADMIN".equals(user.getRole())) {
            throw BusinessException.forbidden("需要管理员权限");
        }

        UserContext.set(new UserContext.Principal(user.getUid(), user.getRole()));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }
        String token = request.getParameter("token");
        return token == null || token.isBlank() ? null : token;
    }
}
