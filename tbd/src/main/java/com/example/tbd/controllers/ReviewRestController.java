package com.example.tbd.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.tbd.RequestDTOS.Review.CreateReviewRequest;
import com.example.tbd.mappers.ReviewMapper;
import com.example.tbd.models.Review;
import com.example.tbd.services.ReviewService;

@RestController
@RequestMapping("/reviews/{interactionId}")
public class ReviewRestController {
    private ReviewService reviewService;
    private ReviewMapper reviewMapper;

    @Autowired
    public ReviewRestController(ReviewService reviewService, ReviewMapper reviewMapper){
        this.reviewService = reviewService;
        this.reviewMapper = reviewMapper;
    }

    @PostMapping("/addReview")
    public ResponseEntity<String> addReview(@PathVariable Long interactionId, @RequestBody CreateReviewRequest newReviewInfo, @RequestParam Long userId){
        HttpHeaders header = new HttpHeaders();
        header.add("Interaction ID: ", interactionId.toString());
        Review newReview = this.reviewService.createReview(interactionId, userId, newReviewInfo);
        return new ResponseEntity<String>("Added review: " +newReview.getReviewText(), header, HttpStatus.ACCEPTED);
    }

}
