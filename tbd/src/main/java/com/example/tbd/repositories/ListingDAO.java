package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tbd.models.Listing;



public interface ListingDAO extends JpaRepository<Listing, Long>{
    Optional<Listing> findByListingId(Long listingId);
    List<Listing> findAll();
    void deleteByListingId(Long listingId);


}
