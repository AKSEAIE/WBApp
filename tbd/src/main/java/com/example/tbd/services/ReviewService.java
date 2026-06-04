package com.example.tbd.services;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.tbd.models.Interaction;
import com.example.tbd.models.Review;
import com.example.tbd.models.User;
import com.example.tbd.repositories.ReviewDAO;
import com.example.tbd.repositories.UserDAO;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class ReviewService {

    private UserDAO userDAO;
    private ReviewDAO reviewDAO;

    @Autowired
    public ReviewService(ReviewDAO reviewDAO, UserDAO userDAO){
        this.reviewDAO = reviewDAO;
        this.userDAO = userDAO;
    }

    public Optional<Review> findByReviewId(Long reviewId){
        Optional<Review> requestedReview = Optional.of(this.reviewDAO.findByReviewId(reviewId).orElseThrow(()-> new RuntimeException("Review does not exist")));
        return requestedReview;
    }

    public List<Review> findByStars(int min, int max){
        if(min < 0){
            throw new RuntimeException("Minimum can't be below zero");
        }

        if (max > 5){
            throw new RuntimeException("Maximum can't be greater than five");
        }

        if(min > max){
            throw new RuntimeException("Minimum can't be greater than the maximum");
        }

        return this.findByStars(min, max);
        
    }

    public Review createReview(Interaction interaction, Long userId, int stars, String reviewText){
        if(!(interaction.isInitiatorConfirmed() && interaction.isOwnerConfirmed())){
            throw new RuntimeException("Interaction must be successful for review to be made");
        }
        User reviewer = this.userDAO.findByUserId(userId).orElseThrow(()-> new RuntimeException("User not found"));
        User reviewee;

        if(reviewer.getUserId() == interaction.getCandidate().getInitiator().getUserId()){//If the reviewer was the initiator then we make the reviewee the owner
            reviewee = interaction.getCandidate().getOwner();
        }      
        else{
            reviewee = interaction.getCandidate().getInitiator();//Otherwise, the reviewer must be the owner, and so the reviewee is the initiator
        }
        
        Review newReview = new Review();
        newReview.setReviewText(reviewText);
        newReview.setReviewerUser(reviewer);
        newReview.setRevieweeUser(reviewee);
        newReview.setStars(stars);

       return this.reviewDAO.save(newReview);
    }
}
