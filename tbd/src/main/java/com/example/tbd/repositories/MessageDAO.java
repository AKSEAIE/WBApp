package com.example.tbd.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.Message;

public interface MessageDAO extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.conversation.conversationId = :conversationId ORDER BY m.timeStamp ASC")
    List<Message> findByConversationId(@Param("conversationId") Long conversationId);
}
