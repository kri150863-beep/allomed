package com.api.allomed.services.impl.message;

import java.time.LocalDateTime;
import java.util.List;

import com.api.allomed.enums.message.MessageTypeEnum;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

import com.api.allomed.entities.message.ChatMessage;
import com.api.allomed.entities.message.ChatNotification;
import com.api.allomed.enums.message.MessageStatusEnum;
import com.api.allomed.repository.message.ChatMessageRepository;
import com.api.allomed.services.interfaces.message.ChatMessageService;
import com.api.allomed.services.interfaces.message.ChatRoomService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ChatServiceImpl implements ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatRoomService chatRoomService;
    private final SimpMessageSendingOperations messagingTemplate;

    public ChatServiceImpl(ChatMessageRepository messageRepository, ChatRoomService chatRoomService, SimpMessageSendingOperations messagingTemplate) {
        this.messageRepository = messageRepository;
        this.chatRoomService = chatRoomService;
        this.messagingTemplate = messagingTemplate;
    }

    public ChatMessage sendMessage(ChatMessage message) {
        message.setChatId(chatRoomService.getChatId(
                message.getSenderId(),
                message.getRecipientId(),
                true));
        message.setTimestamp(LocalDateTime.now());
        message.setStatus(MessageStatusEnum.SENT);
        message.setTypeMessage(MessageTypeEnum.TEXT);

        ChatMessage savedMessage = messageRepository.save(message);

        messagingTemplate.convertAndSendToUser(
                message.getRecipientId(),
                "/queue/messages",
                new ChatNotification(
                        savedMessage.getSenderId(),
                        savedMessage.getContent(),
                        savedMessage.getTimestamp()));

        return savedMessage;
    }

    public List<ChatMessage> getChatMessages(String senderId, String recipientId) {
        String chatId = chatRoomService.getChatId(senderId, recipientId, false);
        return messageRepository.findByChatIdOrderByTimestampAsc(chatId);
    }

    public void markMessagesAsDelivered(String senderId, String recipientId) {
        messageRepository.findBySenderIdAndRecipientIdAndStatus(
            senderId, recipientId, MessageStatusEnum.SENT
        ).forEach(msg -> {
            msg.setStatus(MessageStatusEnum.DELIVERED);
            messageRepository.save(msg);
        });
    }

    public void markMessagesAsRead(String senderId, String recipientId) {
        messageRepository.findBySenderIdAndRecipientIdAndStatus(
            senderId, recipientId, MessageStatusEnum.DELIVERED
        ).forEach(msg -> {
            msg.setStatus(MessageStatusEnum.READ);
            messageRepository.save(msg);
        });
    }
}
