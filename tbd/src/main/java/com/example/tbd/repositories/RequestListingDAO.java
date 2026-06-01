package com.example.tbd.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.enums.Category;
import com.example.tbd.models.RequestListing;

public interface RequestListingDAO extends JpaRepository<RequestListing, Long>{
    Optional<RequestListing> findByListingId(Long listingId);



    List<RequestListing> findAll();

    @Query("SELECT pl FROM RequestListing pl WHERE pl.object.name LIKE CONCAT(%, :name, %) AND pl.status = ACTIVE")
    List<RequestListing> findByName(@Param("name")String name);

    @Query("SELECT pl FROM RequestListing pl WHERE pl.object.category = :category AND pl.status = ACTIVE")
    List<RequestListing> findByCategory(@Param("category")Category category);

    List<RequestListing> findByDateCreatedBetween(LocalDateTime initialTime, LocalDateTime extentTime);


    void deleteByListingId(Long listingId);

}
