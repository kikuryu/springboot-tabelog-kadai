package com.example.nagoyameshi.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.security.UserDetailsImpl;
import com.example.nagoyameshi.service.StripeService;
import com.example.nagoyameshi.service.UserService;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/subscription")
public class SubscriptionController {
    private final StripeService stripeService;
    private final UserService userService;

    public SubscriptionController(StripeService stripeService, UserService userService) {
        this.stripeService = stripeService;
        this.userService = userService;
    }

    @GetMapping("/register")
    public String register(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                           HttpServletRequest request,
                           Model model) {
        User user = userDetailsImpl.getUser();
        String sessionId = stripeService.createStripeSession(user, request);
        model.addAttribute("sessionId", sessionId);
        return "subscription/register";
    }

    @GetMapping("/success")
    public String success(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl, RedirectAttributes redirectAttributes) {
        userService.updateRole(userDetailsImpl.getUser(), "ROLE_PAID");
        redirectAttributes.addFlashAttribute("successMessage", "有料会員への登録が完了しました！全機能をご利用いただけます。");
        return "redirect:/user";
    }

    @GetMapping("/cancel")
    public String cancel() {
        return "subscription/cancel";
    }

    @PostMapping("/delete")
    public String delete(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl, RedirectAttributes redirectAttributes) {
        userService.updateRole(userDetailsImpl.getUser(), "ROLE_GENERAL");
        redirectAttributes.addFlashAttribute("successMessage", "有料プランを解約しました。無料会員へ移行しました。");
        return "redirect:/user";
    }
}
