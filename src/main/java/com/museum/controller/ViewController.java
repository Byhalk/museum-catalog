package com.museum.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Веб-контролер для HTML-сторінок.
 *
 * Різниця між @Controller та @RestController:
 *   @RestController — повертає дані (JSON)
 *   @Controller     — повертає назву HTML-сторінки або redirect
 *
 * Spring Boot автоматично шукає файли в папці src/main/resources/static/
 */
@Controller
public class ViewController {

    // Коли користувач заходить на http://localhost:8080/
    // → перенаправляємо на index.html
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }
}
