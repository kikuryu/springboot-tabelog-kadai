package com.example.nagoyameshi.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.nagoyameshi.entity.Reservation;
import com.example.nagoyameshi.entity.Restaurant;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.form.ReservationInputForm;
import com.example.nagoyameshi.repository.ReservationRepository;
import com.example.nagoyameshi.repository.RestaurantRepository;
import com.example.nagoyameshi.security.UserDetailsImpl;
import com.example.nagoyameshi.service.ReservationService;

@Controller
public class ReservationController {
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationService reservationService;

    public ReservationController(ReservationRepository reservationRepository, RestaurantRepository restaurantRepository,
                               ReservationService reservationService) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations")
    public String index(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                        @PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.DESC) Pageable pageable,
                        Model model) {
        User user = userDetailsImpl.getUser();
        Page<Reservation> reservationPage = reservationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        model.addAttribute("reservationPage", reservationPage);
        return "reservations/index";
    }

    @PostMapping("/restaurants/{id}/reservations/create")
    public String create(@PathVariable(name = "id") Integer id,
                         @ModelAttribute @Validated ReservationInputForm form,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        Restaurant restaurant = restaurantRepository.findById(id).orElse(null);
        if (restaurant == null) return "redirect:/restaurants";

        if (!reservationService.isFutureDateTime(form.getReservationDate(), form.getReservationTime())) {
            FieldError error = new FieldError(bindingResult.getObjectName(), "reservationDate", "過去の日時は指定できません。");
            bindingResult.addError(error);
        }

        if (!reservationService.isWithinBusinessHours(form.getReservationTime(), restaurant)) {
            FieldError error = new FieldError(bindingResult.getObjectName(), "reservationTime", "営業時間外です。");
            bindingResult.addError(error);
        }

        if (!reservationService.isWithinCapacity(form.getNumberOfPeople(), restaurant.getSeatingCapacity())) {
            FieldError error = new FieldError(bindingResult.getObjectName(), "numberOfPeople", "店舗の定員（" + restaurant.getSeatingCapacity() + "名）を超えています。");
            bindingResult.addError(error);
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "予約内容に不備があります。もう一度お試しください。");
            return "redirect:/restaurants/" + id;
        }

        reservationService.create(form, restaurant, userDetailsImpl.getUser());
        redirectAttributes.addFlashAttribute("successMessage", "予約が完了しました。");
        return "redirect:/reservations";
    }

    @PostMapping("/reservations/{id}/delete")
    public String delete(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes) {
        reservationRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "予約をキャンセルしました。");
        return "redirect:/reservations";
    }
}
