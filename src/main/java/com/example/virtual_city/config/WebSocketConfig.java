package com.example.virtual_city.config;

import com.example.virtual_city.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.user.DefaultUserDestinationResolver;
import org.springframework.messaging.simp.user.UserDestinationResolver;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Collections;
import java.util.Map;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .addInterceptors(new JwtHandshakeInterceptor())
                .setHandshakeHandler(handshakeHandler())
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // ✅ Include /user so that convertAndSendToUser() works
        registry.enableSimpleBroker("/user", "/admin", "/seller", "/buyer");
        registry.setApplicationDestinationPrefixes("/app");
        registry.setUserDestinationPrefix("/user");
    }

    @Bean
    public DefaultHandshakeHandler handshakeHandler() {
        return new DefaultHandshakeHandler() {
            @Override
            protected Principal determineUser(ServerHttpRequest request,
                                              WebSocketHandler wsHandler,
                                              Map<String, Object> attributes) {
                String adminId = (String) attributes.get("adminId");
                if (adminId != null) {
                    return () -> {
                        System.out.println("✅ Principal.getName() = " + adminId);
                        return adminId;
                    };
                }
                System.out.println("❌ Missing adminId in handshake attributes");
                return null;
            }
        };
    }

    @Bean
    public UserDestinationResolver userDestinationResolver(SimpUserRegistry simpUserRegistry) {
        return new DefaultUserDestinationResolver(simpUserRegistry);
    }

    public class JwtHandshakeInterceptor implements HandshakeInterceptor {

        @Override
        public boolean beforeHandshake(ServerHttpRequest request,
                                       ServerHttpResponse response,
                                       WebSocketHandler wsHandler,
                                       Map<String, Object> attributes) {
            if (request instanceof ServletServerHttpRequest servletRequest) {
                HttpServletRequest httpRequest = servletRequest.getServletRequest();
                String token = httpRequest.getParameter("token");

                if (token != null && !token.isEmpty()) {
                    try {
                        Claims claims = jwtUtil.extractAllClaims(token);
                        String adminId = (String) claims.get("adminId");

                        attributes.put("token", token);
                        attributes.put("adminId", adminId);
                        attributes.put("email", claims.getSubject());
                        attributes.put("role", claims.get("authorities"));
                        attributes.put("permissions", claims.get("permissions"));

                        System.out.println("🔐 WebSocket extracted adminId: " + adminId);

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(adminId, null, Collections.emptyList());
                        SecurityContextHolder.getContext().setAuthentication(authentication);

                    } catch (Exception e) {
                        System.out.println("❌ WebSocket JWT error: " + e.getMessage());
                    }
                }
            }
            return true;
        }

        @Override
        public void afterHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler wsHandler,
                                   Exception exception) {
            // No-op
        }
    }
}
