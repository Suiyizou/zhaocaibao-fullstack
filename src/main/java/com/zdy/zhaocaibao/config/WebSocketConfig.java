package com.zdy.zhaocaibao.config;

import com.zdy.zhaocaibao.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.security.Principal;
import java.util.Map;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private WebSocketHandshakeInterceptor handshakeInterceptor;

    @Autowired
    private ChatMessageService chatMessageService;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册原生 WebSocket 端点（供@stomp/stompjs 客户端使用）
        registry.addEndpoint("/ws-chat")
                .addInterceptors(handshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // 开启点对点消息 (user 前缀) 和主题消息
        // 注意：/queue 也需要启用，因为个人消息队列使用 /queue 前缀
        registry.enableSimpleBroker("/topic", "/queue");
        // 设置应用级消息的前缀
        registry.setApplicationDestinationPrefixes("/app");
        // 设置用户点对点消息前缀
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
                    // 从 handshake 时设置的 attributes 中获取 principal
                    Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
                    if (sessionAttributes != null && sessionAttributes.containsKey("principal")) {
                        Principal principal = (Principal) sessionAttributes.get("principal");
                        accessor.setUser(principal);
                        System.out.println("=== [STOMP CONNECT] 设置用户 Principal: " + principal.getName());
                    }
                }

                // 处理断开连接事件
                if (accessor != null && StompCommand.DISCONNECT.equals(accessor.getCommand())) {
                    Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
                    if (sessionAttributes != null) {
                        Object userIdObj = sessionAttributes.get("userId");
                        if (userIdObj != null) {
                            Long userId = Long.valueOf(userIdObj.toString());
                            // 更新在线状态为离线
                            chatMessageService.setUserOnline(userId, false);
                            System.out.println("=== [STOMP DISCONNECT] 用户离线：" + userId);
                        }
                    }
                }

                return message;
            }
        });
    }
}
