package com.RestaurantReview.Service;

import com.RestaurantReview.domain.GeoLocation;
import com.RestaurantReview.domain.entities.Address;

public interface GeoLocationService {
    GeoLocation getGeoLocation(Address address);
}
