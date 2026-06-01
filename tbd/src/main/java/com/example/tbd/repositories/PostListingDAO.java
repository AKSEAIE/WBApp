package com.example.tbd.repositories;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.Condition;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.enums.Category;
import com.example.tbd.models.PostListing;

public interface PostListingDAO extends JpaRepository<PostListing, Long> {

    Optional<PostListing> findByListingId(Long listingId);

    List<PostListing> findAll();

    @Query("SELECT pl FROM PostListing pl WHERE pl.object.name LIKE CONCAT(%, :name, %) AND pl.status = ACTIVE")
    List<PostListing> findByName(@Param("name")String name);

    @Query("SELECT pl FROM PostListing pl WHERE pl.object.category = :category AND pl.status = ACTIVE")
    List<PostListing> findByCategory(@Param("category")Category category);

    @Query("SELECT pl FROM PostListing pl WHERE pl.object.condition AND pl.status = ACTIVE")
    List<PostListing> findByCondition(@Param("condition")Condition name);

    List<PostListing> findByDateCreatedBetween(LocalDateTime initialTime, LocalDateTime extentTime);

    

    void deleteByListingId(Long listingId);
}
