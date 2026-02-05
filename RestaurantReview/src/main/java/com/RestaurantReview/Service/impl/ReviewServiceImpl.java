package com.RestaurantReview.Service.impl;

import com.RestaurantReview.Service.ReviewService;
import com.RestaurantReview.domain.ReviewCreateUpdateRequest;
import com.RestaurantReview.domain.entities.Photo;
import com.RestaurantReview.domain.entities.Restaurant;
import com.RestaurantReview.domain.entities.Review;
import com.RestaurantReview.domain.entities.User;
import com.RestaurantReview.exception.RestaurantNotFoundException;
import com.RestaurantReview.exception.ReviewNotAllowedException;
import com.RestaurantReview.repositories.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor

public class ReviewServiceImpl implements ReviewService {

    private final RestaurantRepository restaurantRepository;

    @Override
    public Review createReview(User author, String restaurantId, ReviewCreateUpdateRequest review) {

        Restaurant restaurant = getRestaurantOrThrow(restaurantId);

        boolean hasExistingReview =restaurant.getReviews().stream()
                .anyMatch(r->r.getWrittenBy().getId().equals(author.getId()));

        if(hasExistingReview){
            throw new ReviewNotAllowedException("User has already reviewed this restaurant");

        }

        LocalDateTime now = LocalDateTime.now();

        List<String> photoIds = review.getPhotoIds();
        List<Photo> photos=photoIds.stream().map(photoUrl->Photo.builder()
                .url(photoUrl)
                .uploadDate(now)
                .build()).toList();

        String reviewId = UUID.randomUUID().toString();
        Review reviewTocreate =Review.builder()
                .id(reviewId)
                .content(review.getContent())
                .rating(review.getRating())
                .photos(photos)
                .datePosted(now)
                .lastEdited(now)
                .writtenBy(author)
                .build();

        restaurant.getReviews().add(reviewTocreate);

        updateRestaurantAverageRating(restaurant);

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        return savedRestaurant.getReviews().stream()
                .filter(r->reviewId.equals(r.getId()))
                .findFirst()
                .orElseThrow(()->new RuntimeException("Error retrieving created review"));

    }

    @Override
    public Page<Review> listReviews(String restaurantId, Pageable pageable) {
      Restaurant restaurant=  getRestaurantOrThrow(restaurantId);
      List<Review> reviews=restaurant.getReviews();

      Sort sort=pageable.getSort();

      if(sort.isSorted())
      {
          Sort.Order order=sort.iterator().next();
          String property=order.getProperty();
          boolean isAscending=order.getDirection().isAscending();

          Comparator<Review> comparator=switch(property)
          {
              case "datePosted" -> Comparator.comparing(Review::getDatePosted);
              case "rating" -> Comparator.comparing(Review::getRating);
              default -> Comparator.comparing(Review::getDatePosted);
          };

          reviews.sort(isAscending?comparator:comparator.reversed());

      }
      else{
          reviews.sort(Comparator.comparing(Review::getDatePosted).reversed());
      }

        // Calculate pagination boundaries
        int start = (int) pageable.getOffset();

        // Handle empty pages
        if (start >= reviews.size()) {

            return new PageImpl<>(Collections.emptyList(), pageable, reviews.size());
        }

        int end = Math.min((start + pageable.getPageSize()), reviews.size());
        // Create the page of reviews

        return new PageImpl<>(reviews.subList(start, end), pageable, reviews.size());
    }

    @Override
    public Optional<Review> getReview(String RestaurantId, String reviewId) {
        Restaurant restaurant = getRestaurantOrThrow(RestaurantId);

       return restaurant.getReviews().stream()
                .filter(r->r.getId().equals(reviewId))
                .findFirst();
    }

    @Override
    public Review updateReview(User author, String RestaurantId, String reviewId, ReviewCreateUpdateRequest review) {
        Restaurant restaurant= getRestaurantOrThrow(RestaurantId);

        String authorId=author.getUserName();

        Review existingReview =restaurant.getReviews().stream()
                .filter(r->r.getId().equals(reviewId))
                .findFirst().orElseThrow(()->new ReviewNotAllowedException("Review does not exists"));

        if(!authorId.equals(existingReview.getWrittenBy().getUserName())){
            throw new ReviewNotAllowedException("Cannot update another user's review");
        }

        // Verify the 48-hour edit window
        if (LocalDateTime.now().isAfter(existingReview.getDatePosted().plusHours(48))) {
            throw new ReviewNotAllowedException("Review can no longer be edited (48-hour limit exceeded)");
        }

        // Update the review content
        existingReview.setContent(review.getContent());
        existingReview.setRating(review.getRating());
        existingReview.setLastEdited(LocalDateTime.now());

        // Update photos
        existingReview.setPhotos(review.getPhotoIds().stream()
                .map(url-> {
                    Photo photo = new Photo();
                    photo.setUrl(url);
                    photo.setUploadDate(LocalDateTime.now());
                    return photo;
                }).collect(Collectors.toList()));

        // Recalculate restaurant's average rating
       // updateRestaurantAverageRating(restaurant);

       List<Review> updatedReviews =restaurant.getReviews().stream()
               .filter(r->!reviewId.equals(r.getId()))
               .collect(Collectors.toList());
       updatedReviews.add(existingReview);
       restaurant.setReviews(updatedReviews);
       updateRestaurantAverageRating(restaurant);

       restaurantRepository.save(restaurant);
       return existingReview;

    }

    @Override
    public void deleteReview(String RestaurantId, String reviewId) {
        Restaurant restaurant =getRestaurantOrThrow(RestaurantId);

       List<Review> filteredReviews  =restaurant.getReviews().stream()
                .filter(r->!reviewId.equals(r.getId()))
                .toList();

       restaurant.setReviews(filteredReviews);
       updateRestaurantAverageRating(restaurant);
       restaurantRepository.save(restaurant);


    }

    private Restaurant getRestaurantOrThrow(String restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant with id is not found: " + restaurantId));
    }

    private void updateRestaurantAverageRating(Restaurant restaurant) {
        List<Review> reviews = restaurant.getReviews();

        if (reviews.isEmpty()) {
            restaurant.setAverageRating(0.0f);
        } else {
            double averagerating = reviews.stream()
                    .mapToDouble(r -> Double.parseDouble(r.getRating()))
                    .average()
                    .orElse(0.0);
            restaurant.setAverageRating((float) averagerating);
        }
    }


}
