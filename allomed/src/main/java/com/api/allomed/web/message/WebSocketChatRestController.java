package com.api.allomed.web.message;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.entities.WsChatMessageEntity;
import com.api.allomed.entities.message.ChatMessage;
import com.api.allomed.entities.message.ChatNotification;
import com.api.allomed.services.interfaces.message.ChatMessageService;

import java.util.Objects;

@RestController
public class WebSocketChatRestController {

	private final ChatMessageService messageService;

	private final SimpMessageSendingOperations messagingTemplate;

	public WebSocketChatRestController(ChatMessageService messageService,
			SimpMessageSendingOperations messagingTemplate) {
		this.messageService = messageService;
		this.messagingTemplate = messagingTemplate;
	}

	@MessageMapping("/private-message")
	public void processPrivateMessage(@Payload ChatMessage message) {
		ChatMessage savedMessage = messageService.sendMessage(message);

		// Notify sender that message was saved
		messagingTemplate.convertAndSendToUser(message.getSenderId(), "/queue/private", new ChatNotification(
				savedMessage.getRecipientId(), savedMessage.getContent(), savedMessage.getTimestamp()));
	}

	@MessageMapping("chat.sendMessage")
	@SendTo("/topic/public")
	public WsChatMessageEntity sendMessage(@Payload WsChatMessageEntity msg) {

		System.out.println("Message received from " + msg.getSender() + ": " + msg.getContent());
		return msg;
	}

	@MessageMapping("chat.addUser")
	@SendTo("/topic/chat")
	public WsChatMessageEntity addUser(@Payload WsChatMessageEntity msg, SimpMessageHeaderAccessor headerAccessor) {

		Objects.requireNonNull(headerAccessor.getSessionAttributes()).put("username", msg.getSender());
		System.out.println("User joined: " + msg.getSender());
		return msg;
	}

}
