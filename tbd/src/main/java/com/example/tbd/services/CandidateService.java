package com.example.tbd.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.tbd.ResponseDTOS.Candidate.CandidateResponse;
import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.mappers.CandidateMapper;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Listing;
import com.example.tbd.models.User;
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.utilities.Validation;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class CandidateService {
    private UserService userService;
    private ListingService listingService;
    private CandidateDAO candidateDAO;
    private CandidateMapper candidateMapper;


    @Autowired
    public CandidateService(CandidateDAO candidateDAO, ListingService listingService, UserService userService,  CandidateMapper candidateMapper){
        this.candidateDAO = candidateDAO;
        this.listingService = listingService;
        this.userService = userService;
        this.candidateMapper = candidateMapper;
    }

    public Candidate findByCandidateId(Long candidateId){
        Candidate requestedCandidate = this.candidateDAO.findByCandidateId(candidateId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
        return requestedCandidate;
    }

    /** The candidacy this user holds on this listing, if any. */
    public Candidate findByListingAndInitiator(Long listingId, Long initiatorId){
        return this.candidateDAO.findCandidateByListingIdAndUserId(listingId, initiatorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "You are not a candidate on this listing"));
    }

    public PageResponse<CandidateResponse> findCandidatesByListingId(Long listingId, Pageable pageable){
        return PageResponse.of(this.candidateDAO.findByCandidateListing_ListingId(listingId, pageable),
                this.candidateMapper::ListEntityToResponse);
    }

    public PageResponse<CandidateResponse> findByName(Long listingId, String name, Pageable pageable){
        if(!Validation.fullNameValidation(name)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect name format");
        }
        return PageResponse.of(this.candidateDAO.findByName(listingId, name, pageable),
                this.candidateMapper::ListEntityToResponse);
    }

    /** Erasure only: every candidacy the user is a party to, which carries their threads with it. */
    public List<Candidate> findAllCandidaciesOf(Long userId){
        return this.candidateDAO.findAllByParticipant(userId);
    }

    public void deleteCandidates(List<Candidate> candidates){
        this.candidateDAO.deleteAll(candidates);
    }

    public Candidate createCandidate(Long listingId, Long initiatorId){
        Listing requestedListing = this.listingService.findByListingId(listingId);
        User initiator = this.userService.findByUserId(initiatorId);
        if(initiator.getUserId().equals(requestedListing.getListingsUser().getUserId())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot express interest in your own listing");
        }
        if(this.candidateDAO.findCandidateByListingIdAndUserId(listingId, initiatorId).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already a candidate");
        }

        Candidate newCandidate = new Candidate();
        newCandidate.setInitiator(initiator);
        newCandidate.setCandidateListing(requestedListing);
        newCandidate.setOwner(requestedListing.getListingsUser());

        return this.candidateDAO.save(newCandidate);
    }

    public void updateCandidateStatus(Long candidateId, CandidateStatus cStatus, Long ownerId){
        Candidate requestedCandidate = this.candidateDAO.findByCandidateId(candidateId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
        if(!requestedCandidate.getOwner().getUserId().equals(ownerId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this candidate");
        }
        requestedCandidate.setStatus(cStatus);
        this.candidateDAO.save(requestedCandidate);

    }

    public void updateAllStatusToDismissedByListingId(Long listingId){
        this.candidateDAO.updateAllStatusToDismissedByListingId(listingId);
    }

}
