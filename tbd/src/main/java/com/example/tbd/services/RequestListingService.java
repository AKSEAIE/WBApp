package com.example.tbd.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.enums.Category;
import com.example.tbd.enums.Status;
import com.example.tbd.models.RequestListing;
import com.example.tbd.repositories.RequestListingDAO;

import jakarta.transaction.Transactional;


@Transactional
@Service
public class RequestListingService {
    private RequestListingDAO rListingDAO;

    @Autowired
    public RequestListingService(RequestListingDAO rListingDAO){
        this.rListingDAO = rListingDAO;

    }

     public List<RequestListing> findAll(){
        return this.rListingDAO.findAll();
    }

    public List<RequestListing> findByName(String name){
        return this.rListingDAO.findByName(name);
    }

    public List<RequestListing> findByCategory(Category category){
        return this.findByCategory(category);
    }

    public List<RequestListing> findByDate(LocalDateTime initialTime, LocalDateTime extenDateTime){
        return this.rListingDAO.findByDateCreatedBetween(initialTime, extenDateTime);
    }

    public void updateStatus(Long listingId, Status status){
        RequestListing requestedListing = this.rListingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        if(requestedListing.getStatus() != Status.INTERACTION_INACTIVE){
            throw new RuntimeException("Cannot change status of interaction inactive listing");
        }
        requestedListing.setStatus(status);
        this.rListingDAO.save(requestedListing);
    }

    public void deleteByListingId(Long listingId){
        RequestListing requestedListing = this.rListingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        this.rListingDAO.deleteByListingId(listingId);
    }

}
