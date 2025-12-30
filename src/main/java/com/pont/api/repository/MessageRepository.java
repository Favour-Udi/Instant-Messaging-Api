package com.pont.api.repository;

import com.messaging.api.model.ChatRoom;
import com.messaging.api.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByChatRoomOrderByCreatedAtDesc(ChatRoom chatRoom, Pageable pageable);
    Page<Message> findByContentContainingIgnoreCase(String content, Pageable pageable);
    Page<Message> findByChatRoomAndContentContainingIgnoreCase(ChatRoom chatRoom, String content, Pageable pageable);
}