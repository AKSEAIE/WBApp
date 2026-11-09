package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.Conversation;

public interface ConversationDAO extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByConversationId(Long conversationId);

    @Query("SELECT c FROM Conversation c WHERE c.candidate.candidateId = :candidateId")
    Optional<Conversation> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT c FROM Conversation c WHERE c.candidate.initiator.userId = :userId "
         + "OR c.candidate.owner.userId = :userId ORDER BY c.lastMessageAt DESC")
    Page<Conversation> findByParticipant(@Param("userId") Long userId, Pageable pageable);

    /** Erasure only: every thread the departing user is a party to, so it can be removed. */
    @Query("SELECT c FROM Conversation c WHERE c.candidate.initiator.userId = :userId "
         + "OR c.candidate.owner.userId = :userId")
    List<Conversation> findAllByParticipant(@Param("userId") Long userId);
}
