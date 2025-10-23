package com.api.allomed.configs;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;

import com.api.allomed.entities.WsChatMessageEntity;
import com.api.allomed.enums.message.MessageGroupEnum;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class WsEventListiner {

    private final SimpMessageSendingOperations messageSendingOperations;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {

        log.info("Received a new web socket connection");

        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        log.info("Header accessor: {}", headerAccessor);
        String username = (String) Objects.requireNonNull(headerAccessor.getSessionAttributes()).get("username");
        log.info("Username: {}", username);
        if (username != null) {
            log.info("Username is not null");
            var message = WsChatMessageEntity.builder()
                    .type(MessageGroupEnum.JOIN)
                    .sender(username)
                    .build();
            messageSendingOperations.convertAndSend("/topic/public", message);
        }
    }
    
}
