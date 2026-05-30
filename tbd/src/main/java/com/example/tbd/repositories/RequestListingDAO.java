package com.example.tbd.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.RequestListing;

public interface RequestListingDAO extends JpaRepository<RequestListing, Long>{
    Optional<RequestListing> findByListingId(Long listingId);


    @Query("SELECT rl FROM RequestListing rl WHERE rl.user.userID = :userId")
    List<RequestListing> findAllListingsByUserId(@Param("userId") Long userId);

    List<RequestListing> findByDateCreatedBetween(LocalDateTime initialTime, LocalDateTime extentTime);

    void deleteByListingId(Long listingId);

}
