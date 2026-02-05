package com.RestaurantReview.Service;

import com.RestaurantReview.domain.ReviewCreateUpdateRequest;
import com.RestaurantReview.domain.entities.Review;
import com.RestaurantReview.domain.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ReviewService {
    Review createReview(User author, String restaurantId, ReviewCreateUpdateRequest review);
    Page<Review> listReviews(String restaurantId, Pageable pageable);
    Optional<Review> getReview(String RestaurantId,String reviewId);
    Review updateReview(User author,String RestaurantId, String reviewId, ReviewCreateUpdateRequest review);
    void deleteReview(String RestaurantId, String reviewId);
}
