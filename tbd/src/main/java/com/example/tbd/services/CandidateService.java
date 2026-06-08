package com.example.tbd.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Listing;
import com.example.tbd.models.User;
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.repositories.ListingDAO;
import com.example.tbd.repositories.UserDAO;
import com.example.tbd.utilities.Validation;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class CandidateService {
    private UserDAO userDAO;
    private ListingDAO listingDAO;
    private CandidateDAO candidateDAO;

    @Autowired
    public CandidateService(CandidateDAO candidateDAO, ListingDAO listingDAO, UserDAO userDAO){
        this.candidateDAO = candidateDAO;
        this.listingDAO = listingDAO;
        this.userDAO = userDAO;
    }

    public List<Candidate> findCandidatesByListingId(Long listingId){
        return this.candidateDAO.findByListing_ListingId(listingId);
    }

    public List<Candidate> findByStatus(CandidateStatus status){
        return this.candidateDAO.findByStatus(status);
    }

    public List<Candidate> findByName(String name){
        if(!Validation.nameValidation(name)){
            throw new RuntimeException("Incorrect name format");
        }
        return this.candidateDAO.findByName(name);
    }

    public Candidate createCandidate(Long listingId, Long initiatorId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()->new RuntimeException("Listing doesn't exist"));
        User initiator = this.userDAO.findByUserId(initiatorId).orElseThrow(()-> new RuntimeException("User does not exist"));
        if(this.candidateDAO.findCandidateByListingIdAndUserId(listingId, initiatorId).isPresent()){
            throw new RuntimeException("Already a candidate");
        }

        Candidate newCandidate = new Candidate();
        newCandidate.setInitiator(initiator);
        newCandidate.setCandidateListing(requestedListing);
        newCandidate.setOwner(requestedListing.getListingsUser());

        return this.candidateDAO.save(newCandidate);
    }

    public void updateCandidateStatus(Long candidateId, CandidateStatus cStatus){
        Candidate requestedCandidate = this.candidateDAO.findByCandidateId(candidateId).orElseThrow(()-> new RuntimeException("Candidate not found"));

        requestedCandidate.setStatus(cStatus);

        this.candidateDAO.save(requestedCandidate);

    }

}
