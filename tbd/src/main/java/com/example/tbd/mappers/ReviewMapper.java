package com.example.tbd.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.tbd.RequestDTOS.Review.CreateReviewRequest;
import com.example.tbd.ResponseDTOS.Review.ReviewResponse;
import com.example.tbd.models.Review;

@Mapper(componentModel = "spring")

public interface ReviewMapper {

    @Mapping(target="dateCreated", ignore=true)
    @Mapping(target="reviewerUser", ignore=true)
    @Mapping(target="revieweeUser", ignore=true)
    @Mapping(target="interaction", ignore=true)
    Review ReviewRequestToEntity(CreateReviewRequest reviewCreated);

    ReviewResponse EntityToReviewResponse(Review review);

    List<ReviewResponse> ListEntityToListReviewResponse(List<Review> reviews);
}
