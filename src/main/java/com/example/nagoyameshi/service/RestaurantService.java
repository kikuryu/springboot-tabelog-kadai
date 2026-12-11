package com.example.nagoyameshi.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.example.nagoyameshi.entity.Category;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.form.RestaurantEditForm;
import com.example.nagoyameshi.form.RestaurantRegisterForm;
import com.example.nagoyameshi.repository.CategoryRepository;
import com.example.nagoyameshi.repository.RestaurantRepository;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;

    @Value("${file.upload-dir:src/main/resources/static/storage/}")
    private String uploadDir;

    public RestaurantService(RestaurantRepository restaurantRepository, CategoryRepository categoryRepository) {
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public void create(RestaurantRegisterForm form) {
        Restaurant restaurant = new Restaurant();
        MultipartFile imageFile = form.getImageFile();

        if (imageFile != null && !imageFile.isEmpty()) {
            String imageName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
            copyImageFile(imageFile, imageName);
            restaurant.setImageName(imageName);
        }

        Category category = categoryRepository.findById(form.getCategoryId()).orElse(null);

        restaurant.setName(form.getName());
        restaurant.setDescription(form.getDescription());
        restaurant.setLowestPrice(form.getLowestPrice());
        restaurant.setHighestPrice(form.getHighestPrice());
        restaurant.setPostalCode(form.getPostalCode());
        restaurant.setAddress(form.getAddress());
        restaurant.setOpeningTime(java.sql.Time.valueOf(form.getOpeningTime()));
        restaurant.setClosingTime(java.sql.Time.valueOf(form.getClosingTime()));
        restaurant.setSeatingCapacity(form.getSeatingCapacity());
        restaurant.setCategory(category);

        restaurantRepository.save(restaurant);
    }

    @Transactional
    public void update(RestaurantEditForm form) {
        Restaurant restaurant = restaurantRepository.findById(form.getId()).orElse(null);
        if (restaurant == null) return;

        MultipartFile imageFile = form.getImageFile();
        if (imageFile != null && !imageFile.isEmpty()) {
            String imageName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
            copyImageFile(imageFile, imageName);
            restaurant.setImageName(imageName);
        }

        Category category = categoryRepository.findById(form.getCategoryId()).orElse(null);

        restaurant.setName(form.getName());
        restaurant.setDescription(form.getDescription());
        restaurant.setLowestPrice(form.getLowestPrice());
        restaurant.setHighestPrice(form.getHighestPrice());
        restaurant.setPostalCode(form.getPostalCode());
        restaurant.setAddress(form.getAddress());
        restaurant.setOpeningTime(java.sql.Time.valueOf(form.getOpeningTime()));
        restaurant.setClosingTime(java.sql.Time.valueOf(form.getClosingTime()));
        restaurant.setSeatingCapacity(form.getSeatingCapacity());
        restaurant.setCategory(category);

        restaurantRepository.save(restaurant);
    }

    private void copyImageFile(MultipartFile imageFile, String imageName) {
        try {
            Path filePath = Paths.get(uploadDir + imageName);
            Files.createDirectories(filePath.getParent());
            Files.copy(imageFile.getInputStream(), filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
