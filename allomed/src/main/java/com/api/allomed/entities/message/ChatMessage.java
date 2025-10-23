package com.api.allomed.entities.message;

import java.time.LocalDateTime;
import java.util.Date;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import com.api.allomed.enums.message.MessageStatusEnum;
import com.api.allomed.enums.message.MessageTypeEnum;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String chatId;
    private String senderId;
    private String recipientId;
    private String content;

    @Enumerated(EnumType.STRING)
    private MessageStatusEnum status;

    @Enumerated(EnumType.STRING)
    private MessageTypeEnum typeMessage;

    private LocalDateTime timestamp;

    @CreatedDate
    private Date createdAt;
    @LastModifiedDate
    private Date updatedAt;

    public ChatMessage(String senderId, String recipientId, String content) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.status = MessageStatusEnum.SENT;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }
}
