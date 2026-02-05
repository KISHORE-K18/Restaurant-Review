package com.RestaurantReview.Service.impl;

import ch.qos.logback.core.util.StringUtil;
import com.RestaurantReview.Service.StorageService;
import com.RestaurantReview.exception.StorageException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
@Slf4j
public class FileSystemStorageService implements StorageService {

    @Value("${app.storage.location:uploads}")
    private String storageLocation;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        rootLocation = Paths.get(storageLocation);
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("could not iniatilize storage location", e);
        }
    }

    @Override
    public String store(MultipartFile file, String fileName) {
       try {

           if (file.isEmpty()) {
               throw new StorageException("cannot save file is empty");
           }

           String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
           String finalfileName = fileName + "." + extension;

           Path destinationFile = rootLocation
                   .resolve(Paths.get(finalfileName))
                   .normalize().toAbsolutePath();

           if (!destinationFile.startsWith(this.rootLocation.toAbsolutePath())) {
               throw new StorageException("cannot store files outside specified directory");
           }

           try (InputStream inputStream = file.getInputStream()) {
               Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
           }
           return finalfileName;
       }
       catch (IOException e) {
           throw new StorageException("Failed to store file", e);
       }
    }

    @Override
    public Optional<Resource> loadAsResource(String fileName) {
        try {
            Path file = rootLocation.resolve(fileName);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() || resource.isReadable()) {
                return Optional.of(resource);
            } else {
                return Optional.empty();
            }
        } catch (MalformedURLException e) {
            log.warn("could not read file: %s".formatted(fileName), e);
            return Optional.empty();
        }
    }
}
