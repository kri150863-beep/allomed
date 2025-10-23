package com.api.allomed.repository.message;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.message.ChatMessage;
import com.api.allomed.enums.message.MessageStatusEnum;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByChatIdOrderByTimestampAsc(String chatId);

    List<ChatMessage> findBySenderIdAndRecipientId(String senderId, String recipientId);

    List<ChatMessage> findBySenderIdAndRecipientIdAndStatus(String senderId, String recipientId,
            MessageStatusEnum status);

}