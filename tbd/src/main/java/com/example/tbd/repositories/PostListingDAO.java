package com.example.tbd.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.PostListing;

public interface PostListingDAO extends JpaRepository<PostListing, Long> {

    Optional<PostListing> findByListingId(Long listingId);

    @Query("SELECT rl FROM PostListing rl WHERE rl.userID = :userId")
    List<PostListing> findAllListingsByUserId(@Param("userdD") Long userId);

    List<PostListing> findByDateCreatedBetween(LocalDateTime initialTime, LocalDateTime extentTime);

    void deleteByListingId(Long listingId);
}
