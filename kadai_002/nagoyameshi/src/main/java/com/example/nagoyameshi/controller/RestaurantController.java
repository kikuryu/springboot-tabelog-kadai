package com.example.nagoyameshi.controller;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.nagoyameshi.entity.*;
import com.example.nagoyameshi.form.ReservationInputForm;
import com.example.nagoyameshi.repository.*;
import com.example.nagoyameshi.security.UserDetailsImpl;
import com.example.nagoyameshi.service.FavoriteService;

@Controller
@RequestMapping("/restaurants")
public class RestaurantController {
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteService favoriteService;

    public RestaurantController(RestaurantRepository restaurantRepository, CategoryRepository categoryRepository,
                              ReviewRepository reviewRepository, FavoriteService favoriteService) {
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public String index(@RequestParam(name = "keyword", required = false) String keyword,
                        @RequestParam(name = "categoryId", required = false) Integer categoryId,
                        @RequestParam(name = "price", required = false) Integer price,
                        @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable,
                        Model model) {
        Page<Restaurant> restaurantPage;

        if (keyword != null && !keyword.isEmpty()) {
            restaurantPage = restaurantRepository.findByNameLikeOrAddressLike("%" + keyword + "%", "%" + keyword + "%", pageable);
        } else if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            restaurantPage = restaurantRepository.findByCategory(category, pageable);
        } else if (price != null) {
            restaurantPage = restaurantRepository.findByLowestPriceLessThanEqual(price, pageable);
        } else {
            restaurantPage = restaurantRepository.findAll(pageable);
        }

        List<Category> categories = categoryRepository.findAll();

        model.addAttribute("restaurantPage", restaurantPage);
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("price", price);

        return "restaurants/index";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable(name = "id") Integer id,
                       @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                       Model model) {
        Restaurant restaurant = restaurantRepository.findById(id).orElse(null);
        if (restaurant == null) return "redirect:/restaurants";

        List<Review> reviews = reviewRepository.findByRestaurantOrderByCreatedAtDesc(restaurant);
        boolean isFavorite = false;
        boolean hasUserReviewed = false;
        Integer loginUserId = null;

        if (userDetailsImpl != null) {
            User user = userDetailsImpl.getUser();
            loginUserId = user.getId();
            isFavorite = favoriteService.isFavorite(restaurant, user);
            hasUserReviewed = reviewRepository.existsByRestaurantAndUser(restaurant, user);
        }

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("reviews", reviews);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("hasUserReviewed", hasUserReviewed);
        model.addAttribute("loginUserId", loginUserId);
        model.addAttribute("reservationInputForm", new ReservationInputForm());

        return "restaurants/show";
    }
}
