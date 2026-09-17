package com.example.tbd.services;

import org.springframework.stereotype.Service;

import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Interaction;

@Service
public class CandidateInteractionService {

    private CandidateService candidateService;
    private InteractionService interactionService;

    public CandidateInteractionService(CandidateService candidateService, InteractionService interactionService){
        this.candidateService = candidateService;
        this.interactionService = interactionService;
    }

    public void acceptCandidate(Long listingId ,Long candidateId, Long ownerId){
        this.candidateService.updateCandidateStatus(candidateId, CandidateStatus.ACCEPTED, ownerId);
        this.interactionService.createInteraction(candidateId);
    }

    public void confirm(Long interactionId, Long userId){
        Interaction interaction = this.interactionService.findInteractionById(interactionId);
        if(this.interactionService.confirm(interactionId, userId) == 2){
            this.candidateService.updateAllStatusToDismissedByListingId(interaction.getCandidate().getCandidateListing().getListingId());
        }

    }


}
