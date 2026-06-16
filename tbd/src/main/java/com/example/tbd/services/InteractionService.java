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
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.repositories.InteractionDAO;
import com.example.tbd.repositories.ListingDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class InteractionService {

    private ListingDAO listingDAO;
    private InteractionDAO interactionDAO;
    private CandidateDAO candidateDAO;

    @Autowired
    public InteractionService(InteractionDAO interactionDAO, CandidateDAO candidateDAO, ListingDAO listingDAO){
        this.interactionDAO = interactionDAO;
        this.candidateDAO = candidateDAO;
        this.listingDAO= listingDAO;
    }


    public Optional<Interaction> findInteractionById(Long interactionId){
        return this.interactionDAO.findByInteractionId(interactionId);
    }

    public Interaction createInteraction(Long candidateId){
        Candidate requestedCandidate = this.candidateDAO.findByCandidateId(candidateId).orElseThrow(()-> new RuntimeException("Candidate is not found"));
        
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
            Listing associatedListing = this.listingDAO.findByListingId(requestedInteraction.getCandidate().getCandidateListing().getListingId()).orElseThrow(()->new RuntimeException("Listing doesn't exist"));
            this.candidateDAO.updateAllStatusToDismissedByListingId(associatedListing.getListingId());//Sets all other candidates to dismissed

            if(associatedListing.getObject().getQuantity() > 1){
                associatedListing.getObject().setQuantity(associatedListing.getObject().getQuantity() - 1); //Reduce quantity by one
            }
            else{
                associatedListing.setStatus(Status.INTERACTION_INACTIVE);
            }

    }
}
}
