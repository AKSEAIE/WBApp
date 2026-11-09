package com.example.tbd.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.tbd.ResponseDTOS.Candidate.CandidateResponse;
import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.utilities.PageRequests;
import com.example.tbd.enums.CandidateStatus;
import com.example.tbd.models.Candidate;
import com.example.tbd.services.CandidateInteractionService;
import com.example.tbd.services.CandidateService;

@RestController
@RequestMapping("/listing/{listingId}/candidate")
public class CandidateRestController {
    private CandidateService candidateService;
    private CandidateInteractionService candidateInteractionService;

    @Autowired
    public CandidateRestController(CandidateService candidateService, CandidateInteractionService candidateInteractionService){
        this.candidateService = candidateService;
        this.candidateInteractionService = candidateInteractionService;
    }

    @GetMapping("")
    public ResponseEntity<PageResponse<CandidateResponse>> getCandidatesByListing(@PathVariable Long listingId,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Requested Listing: ", listingId.toString());
        return new ResponseEntity<PageResponse<CandidateResponse>>(
                this.candidateService.findCandidatesByListingId(listingId, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/specificUser")
    public ResponseEntity<PageResponse<CandidateResponse>> getCandidatesByName(@PathVariable Long listingId, @RequestParam String name,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("Requested Listing: ", listingId.toString());
        return new ResponseEntity<PageResponse<CandidateResponse>>(
                this.candidateService.findByName(listingId, name, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

    @PostMapping("/createCandidate")
    public ResponseEntity<String> addCandidate(@PathVariable Long listingId, @AuthenticationPrincipal Long initiatorId){
        HttpHeaders header = new HttpHeaders();
        header.add("Requested Listing: ", listingId.toString());
        Candidate newCandidate = this.candidateService.createCandidate(listingId, initiatorId);
        return new ResponseEntity<String>("Successfully sent: " + newCandidate.getInitiator().getFirstName(), header, HttpStatus.ACCEPTED);
    }

    @PatchMapping("/{candidateId}/status/dismiss")
     public ResponseEntity<String> dismissCandidate(@PathVariable Long listingId, @RequestParam Long candidateId, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Requested Listing: ", listingId.toString());
        this.candidateService.updateCandidateStatus(candidateId, CandidateStatus.DISMISSED, userId);
        return new ResponseEntity<String>("Successfully updated status: " + CandidateStatus.DISMISSED.name(), header, HttpStatus.ACCEPTED);
    }
    @PatchMapping("/{candidateId}/status/accept")
     public ResponseEntity<String> acceptCandidate(@PathVariable Long listingId, @RequestParam Long candidateId, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Requested Listing: ", listingId.toString());
        this.candidateInteractionService.acceptCandidate(listingId, candidateId, userId);
        return new ResponseEntity<String>("Successfully updated status: " + "ACCEPTED", header, HttpStatus.ACCEPTED);
    }
}
