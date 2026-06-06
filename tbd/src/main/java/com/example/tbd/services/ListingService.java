package com.example.tbd.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.RequestDTOS.Object.PostObjectCreationRequest;
import com.example.tbd.RequestDTOS.Object.RequestObjectCreationRequest;
import com.example.tbd.enums.Category;
import com.example.tbd.enums.Status;
import com.example.tbd.models.Candidate;
import com.example.tbd.models.Listing;
import com.example.tbd.repositories.CandidateDAO;
import com.example.tbd.repositories.ListingDAO;
import com.example.tbd.utilities.Validation;
import com.example.tbd.models.Object;
import com.example.tbd.models.PostListing;
import com.example.tbd.models.RequestListing;

import jakarta.transaction.Transactional;


@Transactional
@Service
public class ListingService {

    private CandidateDAO candidateDAO;
    private ObjectService objectService;
    private ListingDAO listingDAO;

    @Autowired
    public ListingService(ListingDAO listingDAO, ObjectService objectService, CandidateDAO candidateDAO){
        this.listingDAO = listingDAO;
        this.candidateDAO = candidateDAO;
        this.objectService = objectService;
    }

    public Listing findListingById(Long listingId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        return requestedListing;

    }

      public List<Listing> findListingByName(String name, String objectType){
        return this.listingDAO.findByName(name, Validation.objectTypeValidation(objectType));
    }

    public List<Listing> findListingByCategory(Category category, String objectType){
        return this.listingDAO.findByCategory(category, Validation.objectTypeValidation(objectType));
    }

    public List<Listing> findListingByPriceRange(Double min, Double max, String objectType){
        if(!Validation.priceValidation(min, max)){
            throw new RuntimeException("Invalid price range");
        }
        return this.listingDAO.findByPriceRange(min, max, Validation.objectTypeValidation(objectType));
    } 

    private void setter(Object assignedObject, Listing assignedListing){
        assignedListing.setStatus(Status.LIVE);
        assignedListing.setDateCreated(LocalDateTime.now());
        assignedListing.setListingsUser(assignedObject.getUser());
        assignedListing.setObject(assignedObject);
    }

    public Listing createPostListing(Listing newListing, PostObjectCreationRequest objectMade, Long userId){
        Object createdObject = this.objectService.createPostObject(objectMade, userId);
        Listing createdListing = new PostListing();
        setter(createdObject, createdListing);
        return this.listingDAO.save(createdListing);
    }

    public Listing createRequestListing(Listing newListing, RequestObjectCreationRequest objectMade, Long userId){
        Object createdObject = this.objectService.createRequestObject(objectMade, userId);
            Listing createdListing = new RequestListing();
            setter(createdObject, createdListing);
            return this.listingDAO.save(createdListing);
        
    }


    public void updateStatus(Long listingId, Status status){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        if(requestedListing.getStatus() != Status.INTERACTION_INACTIVE){
            throw new RuntimeException("Cannot change status of interaction inactive listing");
        }
        requestedListing.setStatus(status);
        this.listingDAO.save(requestedListing);
    }

    public void addCandidate(Long listingId, Candidate candidate){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing does not exist"));
        if(this.candidateDAO.findCandidateByListingIdAndUserId(listingId, candidate.getInitiator().getUserId()).isPresent()){//Check whether a candidate already is within candidate list
            throw new RuntimeException("Candidate already exists within this listing");
        }
        else{
            requestedListing.addCandidate(candidate);
        }
    }

     public void deleteByListingId(Long listingId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        this.listingDAO.deleteByListingId(listingId);
    }
}
