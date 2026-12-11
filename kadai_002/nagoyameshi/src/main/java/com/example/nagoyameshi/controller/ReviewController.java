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
    public String register(@PathVariable(name = "restaurantId") Integer restaurantId,
                           @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
        if (restaurant == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        User user = userDetailsImpl.getUser();
        if (reviewRepository.existsByRestaurantAndUser(restaurant, user)) {
            redirectAttributes.addFlashAttribute("errorMessage", "この店舗にはすでにレビューを投稿済みです。");
            return "redirect:/restaurants/" + restaurantId;
        }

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
        if (restaurant == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        User user = userDetailsImpl.getUser();
        if (reviewRepository.existsByRestaurantAndUser(restaurant, user)) {
            redirectAttributes.addFlashAttribute("errorMessage", "この店舗にはすでにレビューを投稿済みです。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurant);
            return "reviews/register";
        }

        reviewService.create(form, restaurant, user);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを投稿しました。");
        return "redirect:/restaurants/" + restaurantId;
    }

    @GetMapping("/{reviewId}/edit")
    public String edit(@PathVariable(name = "restaurantId") Integer restaurantId,
                       @PathVariable(name = "reviewId") Integer reviewId,
                       @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                       RedirectAttributes redirectAttributes,
                       Model model) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
        if (restaurant == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null || !review.getRestaurant().getId().equals(restaurantId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたレビューが見つかりません。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (!review.getUser().getId().equals(userDetailsImpl.getUser().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "他のユーザーのレビューは編集できません。");
            return "redirect:/restaurants/" + restaurantId;
        }

        ReviewForm form = new ReviewForm();
        form.setScore(review.getScore());
        form.setContent(review.getContent());

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("review", review);
        model.addAttribute("reviewForm", form);
        return "reviews/edit";
    }

    @PostMapping("/{reviewId}/update")
    public String update(@PathVariable(name = "restaurantId") Integer restaurantId,
                         @PathVariable(name = "reviewId") Integer reviewId,
                         @ModelAttribute @Validated ReviewForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
        if (restaurant == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "店舗が存在しません。");
            return "redirect:/restaurants";
        }

        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null || !review.getRestaurant().getId().equals(restaurantId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたレビューが見つかりません。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (!review.getUser().getId().equals(userDetailsImpl.getUser().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "他のユーザーのレビューは編集できません。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurant);
            model.addAttribute("review", review);
            return "reviews/edit";
        }

        reviewService.update(form, review);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを更新しました。");
        return "redirect:/restaurants/" + restaurantId;
    }

    @PostMapping("/{reviewId}/delete")
    public String delete(@PathVariable(name = "restaurantId") Integer restaurantId,
                         @PathVariable(name = "reviewId") Integer reviewId,
                         @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                         RedirectAttributes redirectAttributes) {
        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null || !review.getRestaurant().getId().equals(restaurantId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたレビューが見つかりません。");
            return "redirect:/restaurants/" + restaurantId;
        }

        if (!review.getUser().getId().equals(userDetailsImpl.getUser().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "他のユーザーのレビューは削除できません。");
            return "redirect:/restaurants/" + restaurantId;
        }

        reviewRepository.delete(review);
        redirectAttributes.addFlashAttribute("successMessage", "レビューを削除しました。");
        return "redirect:/restaurants/" + restaurantId;
    }
}
