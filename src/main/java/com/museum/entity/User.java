package com.museum.entity;

import jakarta.persistence.*;

/**
 * Entity-клас "Користувач системи".
 * Таблиця app_users (не "users" — зарезервоване слово в H2).
 */
@Entity
@Table(name = "app_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;    // Логін (для старих: admin/viewer; для нових: email)

    @Column(nullable = false)
    private String password;    // Пароль (BCrypt хеш)

    private String role;        // ROLE_ADMIN або ROLE_VIEWER

    private String fullName;    // Повне ім'я для відображення

    @Column(unique = true)
    private String email;       // Email адреса (унікальна, для нових юзерів = username)

    // ===== КОНСТРУКТОРИ =====

    public User() {}

    // Для старих тестових юзерів (admin, viewer) — без email
    public User(String username, String password, String role, String fullName) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
    }

    // Для нових юзерів через реєстрацію — email як username
    public User(String username, String password, String role, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
    }

    // ===== GETTERS та SETTERS =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
