package com.example.nagoyameshi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.Review;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.form.ReviewForm;
import com.example.nagoyameshi.repository.ReviewRepository;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public void create(ReviewForm form, Restaurant restaurant, User user) {
        Review review = new Review();
        review.setRestaurant(restaurant);
        review.setUser(user);
        review.setScore(form.getScore());
        review.setContent(form.getContent());
        reviewRepository.save(review);
    }

    @Transactional
    public void update(ReviewForm form, Review review) {
        review.setScore(form.getScore());
        review.setContent(form.getContent());
        reviewRepository.save(review);
    }
}
