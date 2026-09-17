package com.example.tbd.controllers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.tbd.services.CandidateInteractionService;

@RestController
public class InteractionRestController {
    private CandidateInteractionService candidateInteractionService;

    @Autowired
    public InteractionRestController(CandidateInteractionService candidateInteractionService){
        this.candidateInteractionService = candidateInteractionService;
    }

    @PatchMapping("interaction/{interactionId}/confirm")
    public ResponseEntity<String> confirmInteraction(@PathVariable Long interactionId, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Interaction Id: ", interactionId.toString());
        this.candidateInteractionService.confirm(interactionId, userId);
        return new ResponseEntity<String>("Successfully confirmed interaction", header, HttpStatus.ACCEPTED);
    }
}
