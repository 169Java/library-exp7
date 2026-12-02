package com.example.library7.config;

import com.example.library7.common.LibraryConstants;
import com.example.library7.common.LoginUser;
import com.example.library7.common.UserContext;
import com.example.library7.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 鉴权拦截器：解析 Authorization 请求头，将登录用户放入当前请求上下文。
 *
 * @author 169Java
 * @date 2026-12-02
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    /** 请求属性名，便于 Controller 或日志读取当前用户 */
    public static final String LOGIN_USER_ATTRIBUTE = "loginUser";

    private final JwtUtil jwtUtil;

    public JwtAuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader(LibraryConstants.TOKEN_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(LibraryConstants.TOKEN_PREFIX)) {
            String token = header.substring(LibraryConstants.TOKEN_PREFIX.length()).trim();
            // 令牌非法时直接抛出业务异常，由全局异常处理器返回统一的 401 结构
            LoginUser user = jwtUtil.parseToken(token);
            request.setAttribute(LOGIN_USER_ATTRIBUTE, user);
            UserContext.set(user);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 线程池会复用线程，请求结束必须清理，防止用户身份串号
        UserContext.clear();
    }
}
