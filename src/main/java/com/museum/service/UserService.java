package com.museum.service;

import com.museum.entity.User;
import com.museum.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Сервіс аутентифікації.
 *
 * UserDetailsService — інтерфейс Spring Security.
 * Spring Security викликає loadUserByUsername() коли хтось намагається увійти.
 * Ми знаходимо користувача в БД і повертаємо його дані Spring Security.
 */
@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Шукаємо користувача в БД
        User user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Користувача не знайдено: " + username));

        // Повертаємо об'єкт Spring Security з даними користувача
        // Spring Security сам перевірить пароль
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())    // BCrypt хеш з БД
                .authorities(user.getRole())     // ROLE_ADMIN або ROLE_VIEWER
                .build();
    }
}
