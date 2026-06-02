package com.example.tbd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
