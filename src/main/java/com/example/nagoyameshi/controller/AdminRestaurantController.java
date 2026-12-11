package com.example.nagoyameshi.controller;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.nagoyameshi.entity.*;
import com.example.nagoyameshi.form.RestaurantEditForm;
import com.example.nagoyameshi.form.RestaurantRegisterForm;
import com.example.nagoyameshi.repository.CategoryRepository;
import com.example.nagoyameshi.repository.RestaurantRepository;
import com.example.nagoyameshi.service.RestaurantService;

@Controller
@RequestMapping("/admin/restaurants")
public class AdminRestaurantController {
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final RestaurantService restaurantService;

    public AdminRestaurantController(RestaurantRepository restaurantRepository, CategoryRepository categoryRepository, RestaurantService restaurantService) {
        this.restaurantRepository = restaurantRepository;
        this.categoryRepository = categoryRepository;
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public String index(Model model, @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable) {
        Page<Restaurant> restaurantPage = restaurantRepository.findAll(pageable);
        model.addAttribute("restaurantPage", restaurantPage);
        return "admin/restaurants/index";
    }

    @GetMapping("/register")
    public String register(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("restaurantRegisterForm", new RestaurantRegisterForm());
        model.addAttribute("categories", categories);
        return "admin/restaurants/register";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute @Validated RestaurantRegisterForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (form.getLowestPrice() != null && form.getHighestPrice() != null && form.getLowestPrice() > form.getHighestPrice()) {
            bindingResult.rejectValue("highestPrice", "price.range", "最高予算は最低予算以上で入力してください。");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "admin/restaurants/register";
        }

        restaurantService.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "店舗を登録しました。");
        return "redirect:/admin/restaurants";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable(name = "id") Integer id, Model model) {
        Restaurant restaurant = restaurantRepository.findById(id).orElse(null);
        if (restaurant == null) return "redirect:/admin/restaurants";

        RestaurantEditForm form = new RestaurantEditForm(
            restaurant.getId(), restaurant.getName(), null, restaurant.getDescription(),
            restaurant.getLowestPrice(), restaurant.getHighestPrice(), restaurant.getPostalCode(),
            restaurant.getAddress(), restaurant.getOpeningTime().toLocalTime(), restaurant.getClosingTime().toLocalTime(),
            restaurant.getSeatingCapacity(), restaurant.getCategory().getId()
        );

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("restaurantEditForm", form);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/restaurants/edit";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable(name = "id") Integer id,
                         @ModelAttribute @Validated RestaurantEditForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        form.setId(id);
        if (form.getLowestPrice() != null && form.getHighestPrice() != null && form.getLowestPrice() > form.getHighestPrice()) {
            bindingResult.rejectValue("highestPrice", "price.range", "最高予算は最低予算以上で入力してください。");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("restaurant", restaurantRepository.findById(id).orElse(null));
            model.addAttribute("categories", categoryRepository.findAll());
            return "admin/restaurants/edit";
        }

        restaurantService.update(form);
        redirectAttributes.addFlashAttribute("successMessage", "店舗情報を更新しました。");
        return "redirect:/admin/restaurants";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes) {
        restaurantRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "店舗を削除しました。");
        return "redirect:/admin/restaurants";
    }
}
