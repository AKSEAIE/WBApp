package com.example.tbd.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tbd.models.Review;

public interface ReviewDAO extends JpaRepository<Review, Long> {


    Optional<Review> findByReviewId(Long reviewId);

    List<Review> findByStarsBetween(int start, int end);
    
    List<Review> findByDateCreated(LocalDateTime dateMade);


    List<Review> findByRevieweeId(Long userId);

}
