package com.example.nagoyameshi.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.nagoyameshi.entity.Category;
import com.example.nagoyameshi.form.CategoryForm;
import com.example.nagoyameshi.repository.CategoryRepository;
import com.example.nagoyameshi.repository.RestaurantRepository;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {
    private final CategoryRepository categoryRepository;
    private final RestaurantRepository restaurantRepository;

    public AdminCategoryController(CategoryRepository categoryRepository, RestaurantRepository restaurantRepository) {
        this.categoryRepository = categoryRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @GetMapping
    public String index(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("categoryForm", new CategoryForm());
        return "admin/categories/index";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute @Validated CategoryForm form,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (form.getName() != null && categoryRepository.findByName(form.getName().trim()) != null) {
            bindingResult.rejectValue("name", "duplicate", "同じカテゴリ名がすでに登録されています。");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "admin/categories/index";
        }

        Category category = new Category();
        category.setName(form.getName().trim());
        categoryRepository.save(category);

        redirectAttributes.addFlashAttribute("successMessage", "カテゴリを追加しました。");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "指定されたカテゴリが見つかりません。");
            return "redirect:/admin/categories";
        }

        if (restaurantRepository.existsByCategoryId(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "「" + category.getName() + "」は店舗に設定されているため削除できません。");
            return "redirect:/admin/categories";
        }

        categoryRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "カテゴリを削除しました。");
        return "redirect:/admin/categories";
    }
}
