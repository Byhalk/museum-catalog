package com.museum.controller;

import com.museum.entity.Exhibit;
import com.museum.service.ExhibitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Контролер — обробляє HTTP-запити від браузера (фронтенду).
 *
 * @RestController   — всі методи автоматично повертають JSON
 * @RequestMapping   — базовий URL: /api/exhibits
 * @CrossOrigin      — дозволяє запити з будь-якого домену (для розробки)
 *
 * HTTP методи:
 *   GET    — отримати дані (читання)
 *   POST   — створити новий запис
 *   PUT    — оновити існуючий запис
 *   DELETE — видалити запис
 */
@RestController
@RequestMapping("/api/exhibits")
@CrossOrigin(origins = "*")
public class ExhibitController {

    @Autowired
    private ExhibitService service;

    // ──────────────────────────────────────────────
    //   GET /api/exhibits
    //   Отримати список ВСІХ експонатів
    // ──────────────────────────────────────────────
    @GetMapping
    public List<Exhibit> getAll() {
        return service.getAllExhibits();
    }

    // ──────────────────────────────────────────────
    //   GET /api/exhibits/{id}
    //   Отримати ОДИН експонат за ID
    //   @PathVariable — витягує {id} з URL
    // ──────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<Exhibit> getById(@PathVariable Long id) {
        return service.getExhibitById(id)
                .map(ResponseEntity::ok)                    // Знайдено → 200 OK
                .orElse(ResponseEntity.notFound().build()); // Не знайдено → 404
    }

    // ──────────────────────────────────────────────
    //   POST /api/exhibits
    //   Додати НОВИЙ експонат
    //   @RequestBody — дані беруться з тіла JSON-запиту
    // ──────────────────────────────────────────────
    @PostMapping
    public Exhibit create(@RequestBody Exhibit exhibit) {
        return service.addExhibit(exhibit);
    }

    // ──────────────────────────────────────────────
    //   PUT /api/exhibits/{id}
    //   ОНОВИТИ існуючий експонат
    // ──────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<Exhibit> update(@PathVariable Long id,
                                          @RequestBody Exhibit exhibit) {
        try {
            return ResponseEntity.ok(service.updateExhibit(id, exhibit));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ──────────────────────────────────────────────
    //   DELETE /api/exhibits/{id}
    //   ВИДАЛИТИ експонат за ID
    // ──────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteExhibit(id);
        return ResponseEntity.ok().build();
    }

    // ──────────────────────────────────────────────
    //   GET /api/exhibits/search
    //   ПОШУК за різними параметрами
    //   Приклади:
    //     /api/exhibits/search?name=Біблія
    //     /api/exhibits/search?category=Зброя
    //     /api/exhibits/search?year=1581
    //     /api/exhibits/search?author=Федоров
    //
    //   @RequestParam(required=false) — параметр необов'язковий
    // ──────────────────────────────────────────────
    @GetMapping("/search")
    public List<Exhibit> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String author) {

        if (name != null && !name.isBlank()) {
            return service.searchByName(name);
        }
        if (category != null && !category.isBlank()) {
            return service.searchByCategory(category);
        }
        if (year != null) {
            return service.searchByYear(year);
        }
        if (author != null && !author.isBlank()) {
            return service.searchByAuthor(author);
        }
        // Якщо нічого не вказано — повертаємо всі
        return service.getAllExhibits();
    }

    // ──────────────────────────────────────────────
    //   GET /api/exhibits/sort/{field}
    //   СОРТУВАННЯ
    //   Приклади:
    //     /api/exhibits/sort/year     — за роком
    //     /api/exhibits/sort/name     — за назвою
    //     /api/exhibits/sort/category — за категорією
    // ──────────────────────────────────────────────
    @GetMapping("/sort/{field}")
    public List<Exhibit> sort(@PathVariable String field) {
        return switch (field) {
            case "year"     -> service.getSortedByYear();
            case "name"     -> service.getSortedByName();
            case "category" -> service.getSortedByCategory();
            default         -> service.getAllExhibits();
        };
    }

    // ──────────────────────────────────────────────
    //   GET /api/exhibits/statistics
    //   СТАТИСТИКА по всіх експонатах
    // ──────────────────────────────────────────────
    @GetMapping("/statistics")
    public Map<String, Object> statistics() {
        return service.getStatistics();
    }
}
