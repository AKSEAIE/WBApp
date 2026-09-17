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
    private ObjectService objectService;

    @Autowired
    public InteractionService(InteractionDAO interactionDAO, CandidateService candidateService, ListingService listingService, ObjectService objectService){
        this.interactionDAO = interactionDAO;
        this.candidateService = candidateService;
        this.listingService= listingService;
        this.objectService = objectService;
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

        if(this.interactionDAO.findCandidateByCandidateId(requestedCandidate.getCandidateId()).isPresent()){
            throw new RuntimeException("Candidate already has an interaction");
        }

        Interaction newInteraction = new Interaction();
        newInteraction.setCandidate(requestedCandidate);
        newInteraction.setDateCreated(LocalDateTime.now());

        return interactionDAO.save(newInteraction);
    }

    public int confirm(Long interactionId, Long userId){
        int check = 0;
        Interaction requestedInteraction = this.interactionDAO.findByInteractionId(interactionId).orElseThrow(()-> new RuntimeException("Interaction doesn't exist"));

        boolean isInitiator = requestedInteraction.getCandidate().getInitiator().getUserId().equals(userId);
        boolean isOwner = requestedInteraction.getCandidate().getOwner().getUserId().equals(userId);

        if(!isInitiator && !isOwner){
            throw new RuntimeException("Not authorized to confirm this interaction");
        }

        if(isInitiator){//Checks if the initiator is the one who confirmed
            requestedInteraction.setInitiatorConfirmed(true);
        }

        if(isOwner){//Checks if the owner is the one who confirmed
            requestedInteraction.setOwnerConfirmed(true);
        }

        if(requestedInteraction.isInitiatorConfirmed() && requestedInteraction.isOwnerConfirmed()){
            Listing associatedListing = this.listingService.findByListingId(requestedInteraction.getCandidate().getCandidateListing().getListingId());
            if(associatedListing.getObject().getQuantity() > 1){
               this.objectService.decrementQuantity(associatedListing.getObject()); //Reduce quantity by one
                check = 1;
            }
            else{
                check = 2;
                associatedListing.setStatus(Status.INTERACTION_INACTIVE);
            }
    }
    return check;
}
}
