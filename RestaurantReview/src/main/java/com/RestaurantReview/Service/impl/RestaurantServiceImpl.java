package com.RestaurantReview.Service.impl;

import com.RestaurantReview.Service.GeoLocationService;
import com.RestaurantReview.Service.RestaurantService;
import com.RestaurantReview.domain.GeoLocation;
import com.RestaurantReview.domain.RestaurantCreateUpdateRequest;
import com.RestaurantReview.domain.entities.Address;
import com.RestaurantReview.domain.entities.Photo;
import com.RestaurantReview.domain.entities.Restaurant;
import com.RestaurantReview.exception.RestaurantNotFoundException;
import com.RestaurantReview.repositories.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {
   private final RestaurantRepository restaurantRepository;
   private final GeoLocationService geoLocationService;

    @Override
    public Restaurant createRestaurant(RestaurantCreateUpdateRequest request) {

        Address address = request.getAddress();
        GeoLocation geoLocation = geoLocationService.getGeoLocation(address);
        GeoPoint geoPoint = new GeoPoint(geoLocation.getLatitude(), geoLocation.getLongitude());

        List<String> photoIds = request.getPhotoIds();
        List<Photo> photos=photoIds.stream().map(photoUrl->Photo.builder()
                .url(photoUrl)
                .uploadDate(LocalDateTime.now())
                .build()).toList();

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .cuisineType(request.getCuisineType())
                .address(address)
                .contactInformation(request.getContactInformation())
                .geolocation(geoPoint)
                .operatingHours(request.getOperatingHours())
                .averageRating(0f)
                .photos(photos)
                .build();
        return restaurantRepository.save(restaurant);
    }

    @Override
    public Page<Restaurant> searchRestaurants(String query, Float minRating, Float latitude, Float longitude, Float radius, Pageable pageable) {

        if(null !=minRating &&(null==query||query.isEmpty())){
            return restaurantRepository.findByAverageRatingGreaterThanEqual(minRating,pageable);
        }

        Float searchMinrating = null==minRating?0f:minRating;

        if(null!=query &&!query.trim().isEmpty()){
            return restaurantRepository.findByQueryAndMinRating(query,searchMinrating,pageable);
        }

        if(null!=latitude &&null != longitude&&null != radius){
            return restaurantRepository.findByLocationNear(latitude,longitude,radius,pageable);
        }
        return restaurantRepository.findAll(pageable);
    }

    @Override
    public Optional<Restaurant> getRestaurant(String id) {
        return restaurantRepository.findById(id);
    }

    @Override
    public Restaurant updateRestaurant(String id, RestaurantCreateUpdateRequest request) {
        Restaurant restaurant =getRestaurant(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant with ID not exists: "+id));

        GeoLocation geoLocation = geoLocationService.getGeoLocation(request.getAddress());
        GeoPoint geoPoint = new GeoPoint(geoLocation.getLatitude(), geoLocation.getLongitude());

        List<String> photoIds = request.getPhotoIds();
        List<Photo> photos=photoIds.stream().map(photoUrl->Photo.builder()
                .url(photoUrl)
                .uploadDate(LocalDateTime.now())
                .build()).toList();

        restaurant.setName(request.getName());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setContactInformation(request.getContactInformation());
        restaurant.setAddress(request.getAddress());
        restaurant.setGeolocation(geoPoint);
        restaurant.setOperatingHours(request.getOperatingHours());
        restaurant.setPhotos(photos);

        return restaurantRepository.save(restaurant);


    }

    @Override
    public void deleteRestaurant(String id) {
        restaurantRepository.deleteById(id);
    }
}
