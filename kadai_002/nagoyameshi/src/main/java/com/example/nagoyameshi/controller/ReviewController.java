package com.example.nagoyameshi.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.nagoyameshi.entity.*;
import com.example.nagoyameshi.form.ReviewForm;
import com.example.nagoyameshi.repository.RestaurantRepository;
import com.example.nagoyameshi.repository.ReviewRepository;
import com.example.nagoyameshi.security.UserDetailsImpl;
import com.example.nagoyameshi.service.ReviewService;

@Controller
@RequestMapping("/restaurants/{restaurantId}/reviews")
public class ReviewController {
    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReviewService reviewService;

    public ReviewController(ReviewRepository reviewRepository, RestaurantRepository restaurantRepository, ReviewService reviewService) {
        this.reviewRepository = reviewRepository;
        this.restaurantRepository = restaurantRepository;
        this.reviewService = reviewService;
    }

    @GetMapping("/register")
    public String register(@PathVariable(name = "restaurantId") Integer restaurantId, Model model) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reviewForm", new ReviewForm());
        return "reviews/register";
    }

    @PostMapping("/create")
    public String create(@PathVariable(name = "restaurantId") Integer restaurantId,
                         @ModelAttribute @Validated ReviewForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurant);
            return "reviews/register";
        }

        reviewService.create(form, restaurant, userDetailsImpl.getUser());
        redirectAttributes.addFlashAttribute("successMessage", "レビューを投稿しました。");
        return "redirect:/restaurants/" + restaurantId;
    }

    @PostMapping("/{reviewId}/delete")
    public String delete(@PathVariable(name = "restaurantId") Integer restaurantId,
                         @PathVariable(name = "reviewId") Integer reviewId,
                         RedirectAttributes redirectAttributes) {
        reviewRepository.deleteById(reviewId);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを削除しました。");
        return "redirect:/restaurants/" + restaurantId;
    }
}
