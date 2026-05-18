package com.museum.entity;

import jakarta.persistence.*;

/**
 * Entity-клас "Експонат".
 *
 * @Entity — говорить Spring що цей клас = таблиця в базі даних.
 * @Table(name="exhibits") — ім'я таблиці в БД.
 * Кожен об'єкт цього класу = один рядок у таблиці.
 */
@Entity
@Table(name = "exhibits")
public class Exhibit {

    // @Id — це первинний ключ (унікальний ідентифікатор)
    // @GeneratedValue — автоматично генерується (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;           // Назва експонату

    @Column(name = "exhibit_year") // "year" може бути зарезервованим словом в H2
    private Integer year;          // Рік створення

    @Column(length = 2000)
    private String description;    // Детальний опис

    private String category;       // Категорія (книга, зброя, меблі...)

    private String author;         // Автор або майстер

    private String material;       // Матеріал виготовлення

    private String dimensions;     // Розміри

    @Column(name = "condition_state") // "condition" — зарезервоване слово в деяких БД
    private String condition;      // Стан збереження

    private String origin;         // Місце походження

    private String photoUrl;       // Посилання на фото (URL)

    // ===========================
    //   КОНСТРУКТОРИ
    // ===========================

    // Порожній конструктор ОБОВ'ЯЗКОВИЙ для JPA!
    public Exhibit() {}

    // Конструктор з усіма полями (використовується в DataInitializer)
    public Exhibit(String name, Integer year, String description, String category,
                   String author, String material, String dimensions,
                   String condition, String origin, String photoUrl) {
        this.name = name;
        this.year = year;
        this.description = description;
        this.category = category;
        this.author = author;
        this.material = material;
        this.dimensions = dimensions;
        this.condition = condition;
        this.origin = origin;
        this.photoUrl = photoUrl;
    }

    // ===========================
    //   GETTERS та SETTERS
    //   (дають доступ до полів ззовні)
    // ===========================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    @Override
    public String toString() {
        return "Exhibit{id=" + id + ", name='" + name + "', year=" + year + ", category='" + category + "'}";
    }
}
