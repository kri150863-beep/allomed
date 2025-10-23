package com.api.allomed.services.interfaces.message;

public interface ChatRoomService {
    
    String getChatId(String senderId, String recipientId, boolean createIfNotExist);
}
