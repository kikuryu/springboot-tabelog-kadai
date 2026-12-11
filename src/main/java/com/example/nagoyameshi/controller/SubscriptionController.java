package com.example.nagoyameshi.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.repository.UserRepository;
import com.example.nagoyameshi.security.UserDetailsImpl;
import com.example.nagoyameshi.service.StripeService;
import com.example.nagoyameshi.service.UserService;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/subscription")
public class SubscriptionController {
    private static final Logger logger = LoggerFactory.getLogger(SubscriptionController.class);

    private final StripeService stripeService;
    private final UserService userService;
    private final UserRepository userRepository;

    public SubscriptionController(StripeService stripeService, UserService userService, UserRepository userRepository) {
        this.stripeService = stripeService;
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/register")
    public String register(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                           RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userDetailsImpl.getUser().getId()).orElse(null);
        if (user != null && "ROLE_PAID".equals(user.getRole().getName())) {
            userService.refreshAuthentication(user);
            redirectAttributes.addFlashAttribute("successMessage", "すでに有料会員として登録済みです。");
            return "redirect:/user";
        }
        return "subscription/register";
    }

    @PostMapping("/create")
    public String create(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userDetailsImpl.getUser().getId()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        if ("ROLE_PAID".equals(user.getRole().getName())) {
            userService.refreshAuthentication(user);
            redirectAttributes.addFlashAttribute("successMessage", "すでに有料会員として登録済みです。");
            return "redirect:/user";
        }

        try {
            String checkoutUrl = stripeService.createStripeSessionUrl(user, request);
            return "redirect:" + checkoutUrl;
        } catch (Exception e) {
            logger.error("Failed to create Stripe Checkout session: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "決済画面の作成に失敗しました。時間をおいて再度お試しください。");
            return "redirect:/subscription/register";
        }
    }

    @GetMapping("/success")
    public String success(@RequestParam(name = "session_id", required = false) String sessionId,
                          @AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                          RedirectAttributes redirectAttributes) {
        Integer userId = userDetailsImpl.getUser().getId();
        User latestUser = userRepository.findById(userId).orElse(null);

        if (latestUser == null) {
            return "redirect:/login";
        }

        // Webhookによる有料会員化が完了するまで、session_idがある場合のみ短時間ポーリングして確認する
        if (sessionId != null && !sessionId.isEmpty() && !"ROLE_PAID".equals(latestUser.getRole().getName())) {
            for (int i = 0; i < 6; i++) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                latestUser = userRepository.findById(userId).orElse(null);
                if (latestUser != null && "ROLE_PAID".equals(latestUser.getRole().getName())) {
                    break;
                }
            }
        }

        if (latestUser != null && "ROLE_PAID".equals(latestUser.getRole().getName())) {
            userService.refreshAuthentication(latestUser);
            redirectAttributes.addFlashAttribute("successMessage", "有料会員への登録が完了しました！全機能をご利用いただけます。");
            return "redirect:/user";
        }

        if (sessionId != null && !sessionId.isEmpty()) {
            redirectAttributes.addFlashAttribute("successMessage", "決済手続きを受け付けました。決済完了通知の反映まで数秒かかる場合があります。しばらくしてからページを再読み込みしてください。");
            return "redirect:/user";
        }

        redirectAttributes.addFlashAttribute("errorMessage", "決済完了の確認ができませんでした。有料会員登録画面から決済手続きを行ってください。");
        return "redirect:/subscription/register";
    }

    @GetMapping("/cancel")
    public String cancel() {
        return "subscription/cancel";
    }

    @PostMapping("/delete")
    public String delete(@AuthenticationPrincipal UserDetailsImpl userDetailsImpl,
                         RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(userDetailsImpl.getUser().getId()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            stripeService.cancelSubscriptions(user);
            userService.updateRole(user, "ROLE_GENERAL");
            User updatedUser = userRepository.findById(user.getId()).orElse(user);
            userService.refreshAuthentication(updatedUser);
            redirectAttributes.addFlashAttribute("successMessage", "有料プランを解約しました。無料会員へ移行しました。");
        } catch (Exception e) {
            logger.error("Failed to cancel Stripe subscription for user {}: {}", user.getEmail(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "有料プランの解約処理に失敗しました。時間をおいて再度お試しください。");
        }

        return "redirect:/user";
    }
}
