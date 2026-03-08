package com.zdy.zhaocaibao.config;

import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.ISysUserService;
import com.zdy.zhaocaibao.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.Map;

/**
 * WebSocket 握手拦截器 - 用于验证 token 并设置用户信息
 */
@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private ISysUserService sysUserService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest serverRequest = (ServletServerHttpRequest) request;
            HttpServletRequest servletRequest = serverRequest.getServletRequest();

            // 获取 token (从 header 或 query 参数)
            String token = servletRequest.getHeader("token");
            if (token == null || token.isEmpty()) {
                token = servletRequest.getParameter("token");
            }

            System.out.println("=== WebSocket 握手，token=" + (token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null"));

            if (token != null && !token.isEmpty()) {
                try {
                    // 解析 token
                    Claims claims = JwtUtils.getClaimsByToken(token);
                    if (claims != null && !JwtUtils.isTokenExpired(claims.getExpiration())) {
                        // 获取用户 ID
                        String userId = claims.getSubject();
                        System.out.println("=== WebSocket 用户 ID: " + userId);

                        // 查询用户信息
                        SysUser user = sysUserService.getById(userId);
                        if (user != null) {
                            // 将用户信息放入 attributes，供后续使用
                            attributes.put("currentUser", user);
                            attributes.put("userId", user.getId());

                            // 设置 Principal，用于 convertAndSendToUser
                            final Long uid = user.getId();
                            attributes.put("principal", new Principal() {
                                @Override
                                public String getName() {
                                    return String.valueOf(uid);
                                }
                            });

                            System.out.println("=== WebSocket 用户认证成功：" + user.getUsername() + ", userId=" + uid);
                            return true;
                        } else {
                            // 用户不存在，但至少保存 userId
                            final Long uid = Long.valueOf(userId);
                            attributes.put("userId", uid);
                            attributes.put("principal", new Principal() {
                                @Override
                                public String getName() {
                                    return String.valueOf(uid);
                                }
                            });
                            System.out.println("=== WebSocket 用户不存在，但保存了 userId: " + userId);
                            return true;
                        }
                    } else {
                        System.err.println("=== WebSocket token 已过期或无效");
                    }
                } catch (Exception e) {
                    System.err.println("=== WebSocket token 解析失败：" + e.getMessage());
                    e.printStackTrace();
                }
            }

            // 临时允许匿名连接，方便调试
            System.err.println("=== WebSocket 认证失败，但允许连接（匿名）");
            return true;
        }

        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 握手后处理，可以留空
    }
}
