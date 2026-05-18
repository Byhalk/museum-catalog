package com.museum.repository;

import com.museum.entity.Exhibit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторій — інтерфейс для роботи з базою даних.
 *
 * Магія Spring Data JPA:
 * Ми тільки оголошуємо методи з певними іменами —
 * Spring автоматично генерує реалізацію!
 *
 * JpaRepository<Exhibit, Long> дає нам готові методи:
 *   - findAll()       — знайти всі
 *   - findById(id)    — знайти за ID
 *   - save(exhibit)   — зберегти (додати або оновити)
 *   - deleteById(id)  — видалити за ID
 *   - count()         — підрахувати кількість
 */
@Repository
public interface ExhibitRepository extends JpaRepository<Exhibit, Long> {

    // Пошук за назвою (частковий збіг, без урахування регістру)
    // "Containing" = LIKE '%...%' в SQL
    // "IgnoreCase" = без різниці великі/малі літери
    List<Exhibit> findByNameContainingIgnoreCase(String name);

    // Пошук за категорією (частковий збіг)
    List<Exhibit> findByCategoryContainingIgnoreCase(String category);

    // Пошук за точним роком
    List<Exhibit> findByYear(Integer year);

    // Пошук за автором (частковий збіг)
    List<Exhibit> findByAuthorContainingIgnoreCase(String author);

    // Всі експонати, відсортовані за роком (від найстарішого)
    List<Exhibit> findAllByOrderByYearAsc();

    // Всі експонати, відсортовані за назвою (А → Я)
    List<Exhibit> findAllByOrderByNameAsc();

    // Всі експонати, відсортовані за категорією (А → Я)
    List<Exhibit> findAllByOrderByCategoryAsc();
}
