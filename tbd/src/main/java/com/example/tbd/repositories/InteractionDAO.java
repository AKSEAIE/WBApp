package com.example.tbd.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tbd.models.Interaction;

public interface InteractionDAO extends JpaRepository<Interaction, Long> {

    Optional<Interaction> findByInteractionId(Long interactionId);
    

}
