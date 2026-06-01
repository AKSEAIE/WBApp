package com.example.tbd.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tbd.enums.Category;
import com.example.tbd.enums.Condition;
import com.example.tbd.enums.Status;
import com.example.tbd.models.PostListing;
import com.example.tbd.repositories.PostListingDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class PostListingService {

    private PostListingDAO pListingDAO;
    
    @Autowired
    public PostListingService(PostListingDAO pListingDAO){
        this.pListingDAO = pListingDAO;
    }

    public List<PostListing> findAll(){
        return this.pListingDAO.findAll();
    }

    public List<PostListing> findByName(String name){
        return this.pListingDAO.findByName(name);
    }

    public List<PostListing> findByCategory(Category category){
        return this.findByCategory(category);
    }

    public List<PostListing> findByCondition(Condition condition){
        return this.findByCondition(condition);
    }

    public List<PostListing> findByDate(LocalDateTime initialTime, LocalDateTime extenDateTime){
        return this.pListingDAO.findByDateCreatedBetween(initialTime, extenDateTime);
    }

    public void updateStatus(Long listingId, Status status){
        PostListing requestedListing = this.pListingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        if(requestedListing.getStatus() != Status.INTERACTION_INACTIVE){
            throw new RuntimeException("Cannot change status of interaction inactive listing");
        }
        requestedListing.setStatus(status);
        this.pListingDAO.save(requestedListing);
    }

    public void deleteByListingId(Long listingId){
        PostListing requestedListing = this.pListingDAO.findByListingId(listingId).orElseThrow(()-> new RuntimeException("Listing doesn't exist"));
        this.pListingDAO.deleteByListingId(listingId);
    }


}
