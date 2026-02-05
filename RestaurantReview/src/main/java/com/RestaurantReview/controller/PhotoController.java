package com.RestaurantReview.controller;

import com.RestaurantReview.Service.PhotoService;
import com.RestaurantReview.domain.dtos.PhotoDto;
import com.RestaurantReview.domain.entities.Photo;
import com.RestaurantReview.mappers.PhotoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/photos")
public class PhotoController {
    private final PhotoService photoService;
    private final PhotoMapper photoMapper;

    @PostMapping
    public PhotoDto uploadPhoto(@RequestParam("file") MultipartFile file) {
        Photo savedPhoto = photoService.uploadPhoto(file);
        return photoMapper.toDto(savedPhoto);
    }

    @GetMapping(path="/{id:.+}")
    public ResponseEntity<Resource> getPhoto(@PathVariable String id)
    {
      return  photoService.getPhotoAsResource(id).map(photo ->
                ResponseEntity.ok()
                        .contentType(
                                MediaTypeFactory.getMediaType(photo)
                                        .orElse(MediaType.APPLICATION_OCTET_STREAM
                        ))
                        .header(HttpHeaders.CONTENT_DISPOSITION,"inline")
                        .body(photo))
                .orElse(ResponseEntity.notFound().build());
    }
}
