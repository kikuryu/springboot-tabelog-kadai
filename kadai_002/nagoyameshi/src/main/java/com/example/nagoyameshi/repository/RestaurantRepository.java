package com.example.nagoyameshi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.nagoyameshi.entity.Category;
import com.example.nagoyameshi.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Integer> {
    Page<Restaurant> findByNameLikeOrAddressLike(String nameKeyword, String addressKeyword, Pageable pageable);
    Page<Restaurant> findByCategory(Category category, Pageable pageable);
    Page<Restaurant> findByLowestPriceLessThanEqual(Integer price, Pageable pageable);
    boolean existsByCategoryId(Integer categoryId);
}
