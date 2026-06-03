package com.example.tbd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.enums.Status;
import com.example.tbd.models.Listing;
import com.example.tbd.repositories.ListingDAO;

import jakarta.transaction.Transactional;


@Transactional
@Service
public class ListingService {

    private ListingDAO listingDAO;

    @Autowired
    public ListingService(ListingDAO listingDAO){
        this.listingDAO = listingDAO;
    }

    public Listing findListingById(Long listingId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        return requestedListing;

    }

    public Listing createListing(Listing newListing){
        return null;
    }


    public void updateStatus(Long listingId, Status status){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        if(requestedListing.getStatus() != Status.INTERACTION_INACTIVE){
            throw new RuntimeException("Cannot change status of interaction inactive listing");
        }
        requestedListing.setStatus(status);
        this.listingDAO.save(requestedListing);
    }

     public void deleteByListingId(Long listingId){
        Listing requestedListing = this.listingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        this.listingDAO.deleteByListingId(listingId);
    }
}
