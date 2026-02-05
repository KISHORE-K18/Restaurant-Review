package com.RestaurantReview.Service.impl;

import com.RestaurantReview.Service.PhotoService;
import com.RestaurantReview.Service.StorageService;
import com.RestaurantReview.domain.entities.Photo;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhotoServiceimpl implements PhotoService {
    private final StorageService storageService;
    @Override
    public Photo uploadPhoto(MultipartFile file) {
        String photoId= UUID.randomUUID().toString();
        String url=storageService.store(file,photoId);

        return Photo.builder()
                .url(url)
                .uploadDate(LocalDateTime.now())
                .build();
    }

    @Override
    public Optional<Resource> getPhotoAsResource(String id) {
        return storageService.loadAsResource(id);
    }
}
