package com.museum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.swing.*;

/**
 * Головний клас програми.
 * При запуску:
 *   1. Показує вікно-інструкцію (хаааааааааай)
 *   2. Запускає Spring Boot сервер у фоні
 *   3. Після натискання кнопки — відкриває браузер
 */
@SpringBootApplication
public class MuseumCatalogApplication {

    public static void main(String[] args) throws Exception {


        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());


        SwingUtilities.invokeLater(() -> {
            WelcomeWindow вікно = new WelcomeWindow();
            вікно.setVisible(true);
        });


        SpringApplication.run(MuseumCatalogApplication.class, args);

        System.out.println("\n==========================================");
        System.out.println("  Музейний каталог успішно запущено!");
        System.out.println("  Відкрий браузер: http://localhost:8080");
        System.out.println("  H2 консоль БД:   http://localhost:8080/h2-console");
        System.out.println("==========================================\n");
    }
}
