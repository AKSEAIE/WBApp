package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.Interaction;

public interface InteractionDAO extends JpaRepository<Interaction, Long> {

    Optional<Interaction> findByInteractionId(Long interactionId);
    

    @Query("SELECT i FROM Interaction i WHERE i.candidate.initiator.userId =:id ")
    Optional<Interaction> findCandidateByCandidateId(@Param("id") Long candidateId);

    /**
     * Erasure. Returns entities rather than running a bulk delete on purpose: a bulk @Modifying
     * delete bypasses the persistence context, leaving Hibernate holding an Interaction that still
     * points at a Candidate deleted moments later, which fails the flush.
     */
    @Query("SELECT i FROM Interaction i WHERE i.candidate.candidateId IN :candidateIds")
    List<Interaction> findByCandidateIds(@Param("candidateIds") List<Long> candidateIds);

}
