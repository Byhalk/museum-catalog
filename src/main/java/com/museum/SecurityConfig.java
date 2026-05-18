package com.museum;

import com.museum.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфігурація Spring Security — хто що може робити. (ти не адмін, експонати не трогать)
 *
 * @Configuration — клас з налаштуваннями
 * @EnableWebSecurity — вмикаємо веб-безпеку
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserService userService;

    /**
     * BCryptPasswordEncoder — шифрує паролі.
     * BCrypt автоматично додає "сіль" (salt) — однаковий пароль
     * щоразу виглядає по-різному в БД. Дуже безпечно.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Головне правило безпеки: хто куди має доступ.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Вимикаємо CSRF для простоти (для навчального проекту)
            .csrf(csrf -> csrf.disable())

            // Дозволяємо H2 консолі завантажуватись в iframe
            .headers(headers -> headers
                    .frameOptions(frame -> frame.sameOrigin()))

            // Хто що може робити
            .authorizeHttpRequests(auth -> auth

                // Сторінка входу, реєстрації та статичні ресурси — доступні всім
                .requestMatchers("/login.html", "/register.html", "/style.css", "/script.js").permitAll()

                // API реєстрації — доступне без входу
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()

                // H2 консоль — доступна всім залогіненим
                .requestMatchers("/h2-console/**").permitAll()

                // GET запити (читання) — для всіх авторизованих
                .requestMatchers(HttpMethod.GET, "/api/**").authenticated()

                // POST, PUT, DELETE — тільки для адміна
                .requestMatchers(HttpMethod.POST,   "/api/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasAuthority("ROLE_ADMIN")

                // Всі інші запити — потрібна авторизація
                .anyRequest().authenticated()
            )

            // Налаштування форми входу
            .formLogin(form -> form
                    .loginPage("/login.html")            // Наша кастомна сторінка входу
                    .loginProcessingUrl("/login")        // Куди відправляється форма
                    .defaultSuccessUrl("/", true)        // Після успішного входу → головна
                    .failureUrl("/login.html?error=true") // При помилці → назад з повідомленням
                    .permitAll()
            )

            // Налаштування виходу
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login.html?logout=true")
                    .permitAll()
            )

            .userDetailsService(userService);

        return http.build();
    }
}
