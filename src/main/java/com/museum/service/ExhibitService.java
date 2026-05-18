package com.museum.service;

import com.museum.entity.Exhibit;
import com.museum.repository.ExhibitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервіс — містить бізнес-логіку програми.
 *
 * Архітектура: Controller → Service → Repository → Database
 *   Контролер отримує HTTP запит
 *   → Сервіс виконує логіку
 *   → Репозиторій звертається до БД
 *
 * @Service — говорить Spring що це сервісний клас
 * @Autowired — Spring автоматично "вставляє" потрібний об'єкт (Dependency Injection)
 */
@Service
public class ExhibitService {

    @Autowired
    private ExhibitRepository repository;

    // ============================================
    //   CRUD ОПЕРАЦІЇ
    // ============================================

    /** Отримати список усіх експонатів */
    public List<Exhibit> getAllExhibits() {
        return repository.findAll();
    }

    /** Знайти один експонат за його ID */
    public Optional<Exhibit> getExhibitById(Long id) {
        return repository.findById(id);
    }

    /** Додати новий експонат до бази даних */
    public Exhibit addExhibit(Exhibit exhibit) {
        return repository.save(exhibit);
    }

    /** Оновити дані існуючого експонату */
    public Exhibit updateExhibit(Long id, Exhibit оновлені) {
        // Знаходимо старий запис, або кидаємо помилку
        Exhibit існуючий = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Експонат з ID " + id + " не знайдено!"));

        // Оновлюємо всі поля
        існуючий.setName(оновлені.getName());
        існуючий.setYear(оновлені.getYear());
        існуючий.setDescription(оновлені.getDescription());
        існуючий.setCategory(оновлені.getCategory());
        існуючий.setAuthor(оновлені.getAuthor());
        існуючий.setMaterial(оновлені.getMaterial());
        існуючий.setDimensions(оновлені.getDimensions());
        існуючий.setCondition(оновлені.getCondition());
        існуючий.setOrigin(оновлені.getOrigin());
        існуючий.setPhotoUrl(оновлені.getPhotoUrl());

        return repository.save(існуючий);
    }

    /** Видалити експонат за ID */
    public void deleteExhibit(Long id) {
        repository.deleteById(id);
    }

    // ============================================
    //   ПОШУК
    // ============================================

    public List<Exhibit> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    public List<Exhibit> searchByCategory(String category) {
        return repository.findByCategoryContainingIgnoreCase(category);
    }

    public List<Exhibit> searchByYear(Integer year) {
        return repository.findByYear(year);
    }

    public List<Exhibit> searchByAuthor(String author) {
        return repository.findByAuthorContainingIgnoreCase(author);
    }

    // ============================================
    //   СОРТУВАННЯ
    // ============================================

    public List<Exhibit> getSortedByYear() {
        return repository.findAllByOrderByYearAsc();
    }

    public List<Exhibit> getSortedByName() {
        return repository.findAllByOrderByNameAsc();
    }

    public List<Exhibit> getSortedByCategory() {
        return repository.findAllByOrderByCategoryAsc();
    }

    // ============================================
    //   СТАТИСТИКА
    // ============================================

    /**
     * Збирає статистику по всіх експонатах.
     * Повертає Map (словник) з різними показниками.
     */
    public Map<String, Object> getStatistics() {
        List<Exhibit> all = repository.findAll();

        // LinkedHashMap зберігає порядок вставки
        Map<String, Object> stats = new LinkedHashMap<>();

        // 1. Загальна кількість
        stats.put("total", all.size());

        // 2. Кількість за категоріями
        // stream() — перебираємо список як потік
        // collect(groupingBy(...)) — групуємо за категорією та рахуємо
        Map<String, Long> заКатегоріями = all.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getCategory() != null ? e.getCategory() : "Без категорії",
                        Collectors.counting()
                ));
        stats.put("byCategory", заКатегоріями);

        // 3. Розподіл за століттями
        Map<String, Long> заСтоліттями = all.stream()
                .filter(e -> e.getYear() != null)
                .collect(Collectors.groupingBy(
                        e -> (e.getYear() / 100 + 1) + " ст.",
                        TreeMap::new,  // Сортуємо ключі
                        Collectors.counting()
                ));
        stats.put("byCentury", заСтоліттями);

        // 4. Найстаріший та найновіший
        all.stream()
                .filter(e -> e.getYear() != null)
                .min(Comparator.comparingInt(Exhibit::getYear))
                .ifPresent(e -> stats.put("oldest", e.getName() + " (" + e.getYear() + " р.)"));

        all.stream()
                .filter(e -> e.getYear() != null)
                .max(Comparator.comparingInt(Exhibit::getYear))
                .ifPresent(e -> stats.put("newest", e.getName() + " (" + e.getYear() + " р.)"));

        // 5. Кількість унікальних категорій
        long унікальніКатегорії = all.stream()
                .map(Exhibit::getCategory)
                .filter(Objects::nonNull)
                .distinct()
                .count();
        stats.put("categoriesCount", унікальніКатегорії);

        return stats;
    }
}
