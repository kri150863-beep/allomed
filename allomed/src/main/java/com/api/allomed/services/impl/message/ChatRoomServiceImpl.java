package com.api.allomed.services.impl.message;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.api.allomed.entities.message.ChatRoom;
import com.api.allomed.repository.message.ChatRoomRepository;
import com.api.allomed.services.interfaces.message.ChatRoomService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ChatRoomServiceImpl implements ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;

    public ChatRoomServiceImpl(ChatRoomRepository chatRoomRepository) {
        this.chatRoomRepository = chatRoomRepository;
    }

    public String getChatId(String senderId, String recipientId, boolean createIfNotExist) {
        String chatId = Stream.of(senderId, recipientId)
                .sorted()
                .collect(Collectors.joining("_"));

        if (createIfNotExist) {
            chatRoomRepository.findByChatId(chatId).orElseGet(() -> {
                ChatRoom chatRoom = new ChatRoom();
                chatRoom.setChatId(chatId);
                chatRoom.setUser1Id(senderId.compareTo(recipientId) < 0 ? senderId : recipientId);
                chatRoom.setUser2Id(senderId.compareTo(recipientId) < 0 ? recipientId : senderId);
                return chatRoomRepository.save(chatRoom);
            });
        }
        return chatId;
    }
}
