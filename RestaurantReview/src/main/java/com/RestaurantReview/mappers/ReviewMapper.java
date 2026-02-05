package com.RestaurantReview.mappers;

import com.RestaurantReview.domain.ReviewCreateUpdateRequest;
import com.RestaurantReview.domain.dtos.ReviewCreateUpdateRequestDto;
import com.RestaurantReview.domain.dtos.ReviewDto;
import com.RestaurantReview.domain.entities.Review;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel="spring",unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReviewMapper {

    ReviewCreateUpdateRequest toReviewCreateUpdateRequest(ReviewCreateUpdateRequestDto dto);

    ReviewDto toReviewDto(Review review);
}

