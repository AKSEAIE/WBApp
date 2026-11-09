package com.example.tbd.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.Message;

public interface MessageDAO extends JpaRepository<Message, Long> {

    /**
     * Newest first, because a paged thread is read backwards from the end: page 0 is what you see
     * when you open it. The view reverses the slice before rendering.
     */
    @Query("SELECT m FROM Message m WHERE m.conversation.conversationId = :conversationId ORDER BY m.timeStamp DESC")
    Page<Message> findByConversationId(@Param("conversationId") Long conversationId, Pageable pageable);
}
