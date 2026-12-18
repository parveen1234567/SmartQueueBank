package com.smartqueue.websocket;

import java.util.List;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.smartqueue.security.JwtUtil;

/**
 * Authenticates STOMP CONNECT frames with the same JWT used by the REST API and restricts subscriptions:
 * a customer may only listen to its own /topic/customer/{userId}; /topic/staff/** is for STAFF and ADMIN.
 */
@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;

    public JwtChannelInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ") || !jwtUtil.isValid(header.substring(7))) {
                throw new MessagingException("Invalid or missing JWT token");
            }
            String token = header.substring(7);
            // The principal name is the numeric user id, used later to authorise subscriptions.
            accessor.setUser(new UsernamePasswordAuthenticationToken(
                    String.valueOf(jwtUtil.getUserId(token)), null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + jwtUtil.getRole(token)))));
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            checkSubscription(accessor);
        }
        return message;
    }

    private void checkSubscription(StompHeaderAccessor accessor) {
        if (!(accessor.getUser() instanceof UsernamePasswordAuthenticationToken auth)) {
            throw new MessagingException("Not authenticated");
        }
        String destination = accessor.getDestination();
        if (destination == null) {
            return;
        }
        if (destination.startsWith("/topic/customer/")) {
            String owner = destination.substring("/topic/customer/".length());
            if (!owner.equals(auth.getName())) {
                throw new MessagingException("You can only subscribe to your own notifications");
            }
        } else if (destination.startsWith("/topic/staff/")) {
            boolean allowed = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF") || a.getAuthority().equals("ROLE_ADMIN"));
            if (!allowed) {
                throw new MessagingException("Only staff and admin can subscribe to staff topics");
            }
        }
    }
}
