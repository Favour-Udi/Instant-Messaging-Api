package com.pont.api.service;

import com.messaging.api.dto.MessageRequest;
import com.messaging.api.dto.MessageResponse;
import com.messaging.api.model.*;
import com.messaging.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChatRoomRepository chatRoomRepository;

    public Page<MessageResponse> getMessagesByRoomId(String roomId, Pageable pageable) {
        ChatRoom chatRoom = chatRoomRepository.findByRoomId(roomId)
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        return messageRepository.findByChatRoomOrderByCreatedAtDesc(chatRoom, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public MessageResponse sendMessage(MessageRequest request, String username) {
        User sender = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatRoom chatRoom = chatRoomRepository.findByRoomId(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        Message message = new Message();
        message.setSender(sender);
        message.setChatRoom(chatRoom);
        message.setContent(request.getContent());
        message.setType(Message.MessageType.valueOf(request.getType()));
        message.setStatus(MessageStatus.SENT);

        if (request.getFileUrl() != null) {
            message.setFileUrl(request.getFileUrl());
            message.setFileName(request.getFileName());
            message.setFileSize(request.getFileSize());
        }

        Message savedMessage = messageRepository.save(message);

        chatRoom.setLastMessageAt(LocalDateTime.now());
        chatRoomRepository.save(chatRoom);

        return toResponse(savedMessage);
    }

    @Transactional
    public void markAsRead(Long messageId, String username) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        message.setStatus(MessageStatus.READ);
        message.setReadAt(LocalDateTime.now());
        messageRepository.save(message);
    }

    @Transactional
    public void deleteMessage(Long messageId, String username) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getSender().getUsername().equals(username)) {
            throw new RuntimeException("You can only delete your own messages");
        }

        message.setDeleted(true);
        message.setContent("[Message deleted]");
        messageRepository.save(message);
    }

    public Page<MessageResponse> searchMessages(String query, String roomId, String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (roomId != null) {
            ChatRoom chatRoom = chatRoomRepository.findByRoomId(roomId)
                    .orElseThrow(() -> new RuntimeException("Chat room not found"));
            return messageRepository.findByChatRoomAndContentContainingIgnoreCase(chatRoom, query, pageable)
                    .map(this::toResponse);
        }

        return messageRepository.findByContentContainingIgnoreCase(query, pageable)
                .map(this::toResponse);
    }

    private MessageResponse toResponse(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .senderUsername(message.getSender().getUsername())
                .senderFullName(message.getSender().getFullName())
                .roomId(message.getChatRoom().getRoomId())
                .content(message.getContent())
                .type(message.getType().name())
                .status(message.getStatus().name())
                .fileUrl(message.getFileUrl())
                .fileName(message.getFileName())
                .fileSize(message.getFileSize())
                .createdAt(message.getCreatedAt())
                .readAt(message.getReadAt())
                .deliveredAt(message.getDeliveredAt())
                .deleted(message.isDeleted())
                .build();
    }
}