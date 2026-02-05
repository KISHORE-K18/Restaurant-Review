package com.RestaurantReview.Service.impl;

import com.RestaurantReview.Service.GeoLocationService;
import com.RestaurantReview.domain.GeoLocation;
import com.RestaurantReview.domain.entities.Address;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class RandomLondonGeoLocation implements GeoLocationService {
    private static final float MIN_LATITUDE = -90.0f;
    private static final float MAX_LATITUDE = 90.0f;
    private static final float MIN_LONGITUDE = -180.0f;
    private static final float MAX_LONGITUDE = 180.0f;

    @Override
    public GeoLocation getGeoLocation(Address address) {
        Random rand = new Random();
        double latitude = MIN_LATITUDE + rand.nextDouble() * MAX_LATITUDE-MIN_LATITUDE;
        double longitude =MIN_LONGITUDE+ rand.nextDouble() * MAX_LONGITUDE-MIN_LONGITUDE;

        return GeoLocation.builder()
                .latitude(latitude)
                .longitude(longitude)
                .build();
    }
}
