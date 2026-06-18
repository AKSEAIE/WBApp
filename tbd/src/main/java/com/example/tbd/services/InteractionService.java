package com.example.tbd.services;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.enums.Status;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Interaction;
import com.example.tbd.models.Listing;
import com.example.tbd.repositories.InteractionDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class InteractionService {

    private ListingService listingService;
    private InteractionDAO interactionDAO;
    private CandidateService candidateService;

    @Autowired
    public InteractionService(InteractionDAO interactionDAO, CandidateService candidateService, ListingService listingService){
        this.interactionDAO = interactionDAO;
        this.candidateService = candidateService;
        this.listingService= listingService;
    }


    public Interaction findInteractionById(Long interactionId){
        Interaction requestedInteraction = this.interactionDAO.findByInteractionId(interactionId).orElseThrow(()->new RuntimeException("Interaction not found"));
        return requestedInteraction;
    }

    public Interaction createInteraction(Long candidateId){
        Candidate requestedCandidate = this.candidateService.findByCandidateId(candidateId);
        
        if(requestedCandidate.getStatus() != CandidateStatus.ACCEPTED){
            throw new RuntimeException("Candidate is not accepted by lister");
        }

        if(this.interactionDAO.findCandidateByCandidateId(candidateId).isPresent()){
            throw new RuntimeException("Candidate already has an interaction");
        }

        Interaction newInteraction = new Interaction();
        newInteraction.setCandidate(requestedCandidate);
        newInteraction.setDateCreated(LocalDateTime.now());

        return interactionDAO.save(newInteraction);
    }

    public void confirm(Long interactionId, Long userId){
        Interaction requestedInteraction = this.interactionDAO.findByInteractionId(interactionId).orElseThrow(()-> new RuntimeException("Interaction doesn't exist"));

        if(requestedInteraction.getCandidate().getInitiator().getUserId() == userId){//Checks if the initiator is the one who confirmed
            requestedInteraction.setInitiatorConfirmed(true);
        }

        if(requestedInteraction.getCandidate().getOwner().getUserId() == userId){//Checks if the owner is the one who confirmed
            requestedInteraction.setOwnerConfirmed(true);
        }

        if(requestedInteraction.isInitiatorConfirmed() && requestedInteraction.isOwnerConfirmed()){
            Listing associatedListing = this.listingService.findByListingId(requestedInteraction.getCandidate().getCandidateListing().getListingId());
            this.candidateService.updateAllStatusToDismissedByListingId(associatedListing.getListingId());//Sets all other candidates to dismissed

            if(associatedListing.getObject().getQuantity() > 1){
                associatedListing.getObject().setQuantity(associatedListing.getObject().getQuantity() - 1); //Reduce quantity by one
            }
            else{
                associatedListing.setStatus(Status.INTERACTION_INACTIVE);
            }

    }
}
}
