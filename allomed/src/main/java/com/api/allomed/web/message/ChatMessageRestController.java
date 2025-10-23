package com.api.allomed.web.message;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.entities.message.ChatMessage;
import com.api.allomed.services.interfaces.message.ChatMessageService;

@RestController
@RequestMapping("/chat")
public class ChatMessageRestController {

	private final ChatMessageService messageService;

	public ChatMessageRestController(ChatMessageService messageService) {
		this.messageService = messageService;
	}

	@GetMapping("/messages/{senderId}/{recipientId}")
	public ResponseEntity<List<ChatMessage>> getChatMessages(@PathVariable String senderId,
			@PathVariable String recipientId) {
		return ResponseEntity.ok(messageService.getChatMessages(senderId, recipientId));
	}

	@PostMapping("/messages")
	public ResponseEntity<ChatMessage> sendMessage(@RequestBody ChatMessage message) {
		return ResponseEntity.ok(messageService.sendMessage(message));
	}

	@PutMapping("/messages/delivered/{senderId}/{recipientId}")
	public ResponseEntity<Void> markAsDelivered(@PathVariable String senderId, @PathVariable String recipientId) {
		messageService.markMessagesAsDelivered(senderId, recipientId);
		return ResponseEntity.ok().build();
	}

	@PutMapping("/messages/read/{senderId}/{recipientId}")
	public ResponseEntity<Void> markAsRead(@PathVariable String senderId, @PathVariable String recipientId) {
		messageService.markMessagesAsRead(senderId, recipientId);
		return ResponseEntity.ok().build();
	}
}
