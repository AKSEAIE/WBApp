package com.example.tbd.services;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.tbd.RequestDTOS.Review.CreateReviewRequest;
import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.ResponseDTOS.Review.ReviewResponse;
import com.example.tbd.mappers.ReviewMapper;
import com.example.tbd.models.Interaction;
import com.example.tbd.models.Review;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ReviewDAO;
import jakarta.transaction.Transactional;

@Transactional
@Service
public class ReviewService {
    private ReviewMapper reviewMapper;
    private InteractionService interactionService;
    private UserService userService;
    private ReviewDAO reviewDAO;

    @Autowired
    public ReviewService(ReviewDAO reviewDAO, UserService userService, InteractionService interactionService, ReviewMapper reviewMapper){
        this.reviewDAO = reviewDAO;
        this.userService = userService;
        this.interactionService = interactionService;
        this.reviewMapper = reviewMapper;
    }

    public Optional<Review> findByReviewId(Long reviewId){
        Optional<Review> requestedReview = Optional.of(this.reviewDAO.findByReviewId(reviewId).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review does not exist")));
        return requestedReview;
    }

    public PageResponse<ReviewResponse> findReviewsByUser(Long userId, Pageable pageable){
        return PageResponse.of(this.reviewDAO.findByRevieweeUser_UserId(userId, pageable),
                this.reviewMapper::ListEntityToListReviewResponse);
    }

    public List<Review> findByStars(int min, int max){
        if(min < 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum can't be below zero");
        }

        if (max > 5){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum can't be greater than five");
        }

        if(min > max){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum can't be greater than the maximum");
        }

        // Called itself here rather than the DAO, so any call was an immediate StackOverflowError.
        return this.reviewDAO.findByStarsBetween(min, max);
    }

    public Review createReview(Long interactionId, Long userId, CreateReviewRequest newReviewInfo){
        Interaction interaction = this.interactionService.findInteractionById(interactionId);
        if(!(interaction.isInitiatorConfirmed() && interaction.isOwnerConfirmed())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Interaction must be successful for review to be made");
        }
        User reviewer = this.userService.findByUserId(userId);
        User reviewee;

        if(reviewer.getUserId().equals(interaction.getCandidate().getInitiator().getUserId())){//If the reviewer was the initiator then we make the reviewee the owner
            reviewee = interaction.getCandidate().getOwner();
        }
        else if(reviewer.getUserId().equals(interaction.getCandidate().getOwner().getUserId())){
            reviewee = interaction.getCandidate().getInitiator();//Otherwise, the reviewer must be the owner, and so the reviewee is the initiator
        }
        else{
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to review this interaction");
        }

        Review newReview = this.reviewMapper.ReviewRequestToEntity(newReviewInfo);
        newReview.setReviewerUser(reviewer);
        newReview.setRevieweeUser(reviewee);
        // The mapper ignores both of these, and dateCreated is NOT NULL, so a review could never save.
        newReview.setInteraction(interaction);
        newReview.setDateCreated(LocalDateTime.now());
       return this.reviewDAO.save(newReview);
    }
}
