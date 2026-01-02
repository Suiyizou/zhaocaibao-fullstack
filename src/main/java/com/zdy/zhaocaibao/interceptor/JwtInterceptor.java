package com.zdy.zhaocaibao.interceptor;

import com.zdy.zhaocaibao.common.exception.ServiceException;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.ISysUserService;
import com.zdy.zhaocaibao.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private ISysUserService sysUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 如果不是映射到方法直接通过
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 1. 获取token
        String token = request.getHeader("token");
        if (!StringUtils.hasText(token)) {
            throw new ServiceException(401, "无token，请重新登录");
        }

        // 2. 解析token
        Claims claims = JwtUtils.getClaimsByToken(token);
        if (claims == null || JwtUtils.isTokenExpired(claims.getExpiration())) {
            throw new ServiceException(401, "token失效，请重新登录");
        }

        // 3. 获取用户ID
        String userId = claims.getSubject();
        
        // 4. 校验用户是否存在 (可选，为了更安全)
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            throw new ServiceException(401, "用户不存在，请重新登录");
        }

        // 5. 将用户信息存入request，方便后续使用
        request.setAttribute("currentUser", user);

        return true;
    }
}
