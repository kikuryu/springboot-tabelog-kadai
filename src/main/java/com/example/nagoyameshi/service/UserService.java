package com.example.nagoyameshi.service;

import java.util.UUID;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.nagoyameshi.entity.Role;
import com.example.nagoyameshi.entity.User;
import com.example.nagoyameshi.entity.VerificationToken;
import com.example.nagoyameshi.form.SignupForm;
import com.example.nagoyameshi.form.UserEditForm;
import com.example.nagoyameshi.repository.RoleRepository;
import com.example.nagoyameshi.repository.UserRepository;
import com.example.nagoyameshi.repository.VerificationTokenRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender javaMailSender;

    public UserService(UserRepository userRepository, RoleRepository roleRepository,
                       VerificationTokenRepository verificationTokenRepository,
                       PasswordEncoder passwordEncoder, JavaMailSender javaMailSender) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.javaMailSender = javaMailSender;
    }

    public boolean isEmailRegistered(String email) {
        return userRepository.findByEmail(email) != null;
    }

    public boolean isSamePassword(String password, String passwordConfirmation) {
        return password != null && password.equals(passwordConfirmation);
    }

    @Transactional
    public User create(SignupForm signupForm) {
        User user = new User();
        Role role = roleRepository.findByName("ROLE_GENERAL");

        user.setName(signupForm.getName());
        user.setFurigana(signupForm.getFurigana());
        user.setPostalCode(signupForm.getPostalCode());
        user.setAddress(signupForm.getAddress());
        user.setPhoneNumber(signupForm.getPhoneNumber());
        user.setEmail(signupForm.getEmail());
        user.setPassword(passwordEncoder.encode(signupForm.getPassword()));
        user.setRole(role);
        user.setEnabled(false);

        User savedUser = userRepository.save(user);

        // Verification token
        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = new VerificationToken();
        verificationToken.setUser(savedUser);
        verificationToken.setToken(token);
        verificationTokenRepository.save(verificationToken);

        return savedUser;
    }

    public void sendVerificationEmail(User user, String requestUrl) {
        VerificationToken verificationToken = verificationTokenRepository.findByUser(user);
        String token = verificationToken.getToken();

        String recipient = user.getEmail();
        String subject = "【NAGOYAMESHI】会員登録のメール認証";
        String confirmationUrl = requestUrl + "/verify?token=" + token;
        String message = "以下のリンクをクリックして、会員登録を完了してください。\n" + confirmationUrl;

        // ログからも認証URLを確認できるよう出力
        System.out.println("認証URL: " + confirmationUrl);

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setTo(recipient);
            mailMessage.setSubject(subject);
            mailMessage.setText(message);
            javaMailSender.send(mailMessage);
        } catch (Exception e) {
            System.err.println("メール送信エラー: " + e.getMessage());
        }
    }

    @Transactional
    public boolean verifyToken(String token) {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token);
        if (verificationToken != null) {
            User user = verificationToken.getUser();
            user.setEnabled(true);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    @Transactional
    public void update(UserEditForm userEditForm, User user) {
        user.setName(userEditForm.getName());
        user.setFurigana(userEditForm.getFurigana());
        user.setPostalCode(userEditForm.getPostalCode());
        user.setAddress(userEditForm.getAddress());
        user.setPhoneNumber(userEditForm.getPhoneNumber());
        user.setEmail(userEditForm.getEmail());
        userRepository.save(user);
    }

    @Transactional
    public void updateRole(User user, String roleName) {
        Role role = roleRepository.findByName(roleName);
        if (role != null) {
            user.setRole(role);
            userRepository.save(user);
        }
    }

    @Transactional
    public void updateRoleAndStripeCustomerId(User user, String roleName, String stripeCustomerId) {
        Role role = roleRepository.findByName(roleName);
        if (role != null) {
            user.setRole(role);
        }
        if (stripeCustomerId != null && !stripeCustomerId.isEmpty()) {
            user.setStripeCustomerId(stripeCustomerId);
        }
        userRepository.save(user);
    }

    public void refreshAuthentication(User user) {
        if (user == null) return;
        org.springframework.security.core.Authentication currentAuth =
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (currentAuth == null) return;

        com.example.nagoyameshi.security.UserDetailsImpl updatedUserDetails =
            new com.example.nagoyameshi.security.UserDetailsImpl(user);
        org.springframework.security.authentication.UsernamePasswordAuthenticationToken newAuth =
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                updatedUserDetails,
                currentAuth.getCredentials(),
                updatedUserDetails.getAuthorities()
            );
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(newAuth);
    }
}
