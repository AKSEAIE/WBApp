package com.example.tbd.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.tbd.models.Review;

public interface ReviewDAO extends JpaRepository<Review, Long> {


    Optional<Review> findByReviewId(Long reviewId);

    List<Review> findByStarsBetween(int start, int end);

    Page<Review> findByRevieweeUser_UserId(Long userId, Pageable pageable);

    /** A user cannot review the same interaction twice. */
    boolean existsByInteraction_InteractionIdAndReviewerUser_UserId(Long interactionId, Long reviewerId);

    /**
     * Erasure: every review the user is either side of. Entities rather than a bulk delete, so the
     * persistence context stays in step with what has actually been removed.
     */
    @Query("SELECT r FROM Review r WHERE r.revieweeUser.userId = :userId OR r.reviewerUser.userId = :userId")
    List<Review> findAllInvolving(@Param("userId") Long userId);

}
