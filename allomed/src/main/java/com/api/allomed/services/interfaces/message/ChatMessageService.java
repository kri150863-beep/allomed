package com.api.allomed.services.interfaces.message;

import java.util.List;

import com.api.allomed.entities.message.ChatMessage;

public interface ChatMessageService {

    ChatMessage sendMessage(ChatMessage message);

    List<ChatMessage> getChatMessages(String senderId, String recipientId);

    void markMessagesAsDelivered(String senderId, String recipientId);

    void markMessagesAsRead(String senderId, String recipientId);
}
