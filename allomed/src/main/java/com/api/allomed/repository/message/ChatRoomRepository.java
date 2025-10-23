package com.api.allomed.repository.message;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.api.allomed.entities.message.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    Optional<ChatRoom> findByChatId(String chatId);

    // Optional<ChatRoom> findByUser1IdAndUser2Id(String user1Id, String user2Id);
}
