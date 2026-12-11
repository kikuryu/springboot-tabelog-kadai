package com.example.nagoyameshi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.nagoyameshi.entity.Favorite;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.repository.FavoriteRepository;

@Service
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    public boolean isFavorite(Restaurant restaurant, User user) {
        if (user == null) return false;
        return favoriteRepository.findByRestaurantAndUser(restaurant, user) != null;
    }

    @Transactional
    public void addFavorite(Restaurant restaurant, User user) {
        if (!isFavorite(restaurant, user)) {
            Favorite favorite = new Favorite();
            favorite.setRestaurant(restaurant);
            favorite.setUser(user);
            favoriteRepository.save(favorite);
        }
    }

    @Transactional
    public void removeFavorite(Restaurant restaurant, User user) {
        Favorite favorite = favoriteRepository.findByRestaurantAndUser(restaurant, user);
        if (favorite != null) {
            favoriteRepository.delete(favorite);
        }
    }
}
