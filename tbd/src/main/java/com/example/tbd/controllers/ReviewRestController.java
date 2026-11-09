package com.example.tbd.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.tbd.RequestDTOS.Review.CreateReviewRequest;
import com.example.tbd.ResponseDTOS.PageResponse;
import com.example.tbd.ResponseDTOS.Review.ReviewResponse;
import com.example.tbd.utilities.PageRequests;
import com.example.tbd.models.Review;
import com.example.tbd.services.ReviewService;

@RestController
@RequestMapping("/reviews")
public class ReviewRestController {
    private ReviewService reviewService;

    @Autowired
    public ReviewRestController(ReviewService reviewService){
        this.reviewService = reviewService;
    }

    @PostMapping("/{interactionId}/addReview")
    public ResponseEntity<String> addReview(@PathVariable Long interactionId, @RequestBody CreateReviewRequest newReviewInfo, @AuthenticationPrincipal Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Interaction ID: ", interactionId.toString());
        Review newReview = this.reviewService.createReview(interactionId, userId, newReviewInfo);
        return new ResponseEntity<String>("Added review: " +newReview.getReviewText(), header, HttpStatus.ACCEPTED);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<PageResponse<ReviewResponse>> getReviewsByUser(@PathVariable Long userId,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        HttpHeaders header = new HttpHeaders();
        header.add("User: ", userId.toString());
        return new ResponseEntity<PageResponse<ReviewResponse>>(
                this.reviewService.findReviewsByUser(userId, PageRequests.of(page, size)), header, HttpStatus.ACCEPTED);
    }

}
