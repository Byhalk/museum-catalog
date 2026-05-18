package com.museum.controller;

import com.museum.entity.User;
import com.museum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Контролер для аутентифікації та реєстрації.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // ──────────────────────────────────────────────
    //   GET /api/auth/me — поточний користувач
    // ──────────────────────────────────────────────
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        Map<String, Object> info = new LinkedHashMap<>();
        info.put("username", auth.getName());
        info.put("role", auth.getAuthorities().iterator().next().getAuthority());

        userRepository.findByUsername(auth.getName()).ifPresent(u -> {
            info.put("fullName", u.getFullName());
            if (u.getEmail() != null) info.put("email", u.getEmail());
        });

        return ResponseEntity.ok(info);
    }

    // ──────────────────────────────────────────────
    //   POST /api/auth/register — реєстрація
    // ──────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> дані) {

        // Отримуємо дані з запиту (без апострофів у назвах змінних!)
        String повнеІмя      = дані.getOrDefault("fullName", "").trim();
        String email         = дані.getOrDefault("email", "").trim().toLowerCase();
        String пароль        = дані.getOrDefault("password", "");
        String підтвердження = дані.getOrDefault("confirmPassword", "");

        // ── Валідація ──

        if (повнеІмя.isEmpty()) {
            return помилка("Введіть ваше повне ім'я");
        }

        if (email.isEmpty() || !email.contains("@")) {
            return помилка("Введіть коректну email адресу");
        }

        if (пароль.length() < 6) {
            return помилка("Пароль має бути не менше 6 символів");
        }

        if (!пароль.equals(підтвердження)) {
            return помилка("Паролі не співпадають");
        }

        // ── Перевірка чи email вже зайнятий ──

        if (userRepository.existsByEmail(email) || userRepository.existsByUsername(email)) {
            return помилка("Цей email вже зареєстрований. Спробуй увійти.");
        }

        // ── Створення нового користувача ──

        User новийЮзер = new User(
                email,                             // username = email
                passwordEncoder.encode(пароль),    // BCrypt шифрування
                "ROLE_VIEWER",                     // нові юзери = переглядачі
                повнеІмя,
                email
        );

        userRepository.save(новийЮзер);

        System.out.println("Новий користувач: " + email + " (" + повнеІмя + ")");

        Map<String, Object> відповідь = new LinkedHashMap<>();
        відповідь.put("success", true);
        відповідь.put("message", "Реєстрація успішна! Тепер ти можеш увійти.");

        return ResponseEntity.ok(відповідь);
    }

    // Допоміжний метод — повертає відповідь з помилкою
    private ResponseEntity<Map<String, Object>> помилка(String повідомлення) {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("success", false);
        resp.put("message", повідомлення);
        return ResponseEntity.badRequest().body(resp);
    }
}
