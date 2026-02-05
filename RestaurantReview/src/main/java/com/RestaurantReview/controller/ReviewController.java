package com.RestaurantReview.controller;

import com.RestaurantReview.Service.ReviewService;
import com.RestaurantReview.domain.ReviewCreateUpdateRequest;
import com.RestaurantReview.domain.dtos.ReviewCreateUpdateRequestDto;
import com.RestaurantReview.domain.dtos.ReviewDto;
import com.RestaurantReview.domain.entities.Review;
import com.RestaurantReview.domain.entities.User;
import com.RestaurantReview.mappers.ReviewMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    @PostMapping
    public ResponseEntity<ReviewDto> createReview(
            @PathVariable String restaurantId,
            @RequestBody ReviewCreateUpdateRequestDto review) {

        ReviewCreateUpdateRequest reviewCreateUpdateRequest = reviewMapper.toReviewCreateUpdateRequest(review);

        User user =getuser();
      Review createdReview=  reviewService.createReview(user, restaurantId, reviewCreateUpdateRequest);

      return ResponseEntity.ok(reviewMapper.toReviewDto(createdReview));

    }

    @GetMapping
    public Page<ReviewDto> listReviews(
            @PathVariable String restaurantId,
            @PageableDefault (
                    size = 20,
                    page = 0,
                    sort="datePosted",
                    direction=Sort.Direction.DESC
            ) Pageable pageable) {

        return reviewService.listReviews(restaurantId, pageable)
       .map(reviewMapper::toReviewDto);

    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewDto> getReview(
            @PathVariable String restaurantId,
            @PathVariable String reviewId
    ){
       return reviewService.getReview(restaurantId, reviewId)
                .map(reviewMapper::toReviewDto)
                .map(ResponseEntity::ok)
                .orElseGet(()->ResponseEntity.noContent().build());
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewDto> updateReview(
            @PathVariable String restaurantId,
            @PathVariable String reviewId,
            @Valid @RequestBody ReviewCreateUpdateRequestDto review
           ) {

        // Convert the DTO to domain object
        ReviewCreateUpdateRequest reviewCreateUpdateRequest =
                reviewMapper.toReviewCreateUpdateRequest(review);

        // Extract user information from JWT
        User user = getuser();

        // Call service to perform update
        Review updatedReview = reviewService.updateReview(
                user,
                restaurantId,
                reviewId,
                reviewCreateUpdateRequest);
        // Return updated review
        return ResponseEntity.ok(reviewMapper.toReviewDto(updatedReview));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable String restaurantId,
            @PathVariable String reviewId
    ) {
        reviewService.deleteReview(restaurantId, reviewId);
        return ResponseEntity.noContent().build();
    }

    private User getuser()
     {
         return User.builder()
                 .id(UUID.randomUUID().toString())
                 .userName("Kishore")
                 .givenName("given_name")
                 .familyName("family_name")
                 .build();
     }
}
