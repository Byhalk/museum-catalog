# Архітектура проекту

> Як влаштована програма "зсередини"

---

## Загальна ідея

Програма побудована за шаблоном **MVC (Model — View — Controller)**  
і використовує **багаторівневу архітектуру** (Layered Architecture).

```
Браузер (користувач)
       ↕  HTTP запити
   Controller  ← приймає запити, відповідає JSON
       ↕
    Service    ← виконує логіку (перевірки, обрахунки)
       ↕
  Repository   ← спілкується з базою даних
       ↕
  Entity / БД  ← таблиці в H2
```

**Чому так?**  
Кожен рівень відповідає тільки за своє — це робить код зрозумілим і легким для зміни.

---

## Рівень 1: Entity (Сутності)

**Де знаходяться:** `src/main/java/com/museum/entity/`

Entity — це Java-клас, що відповідає таблиці в базі даних.  
Кожне поле класу = колонка в таблиці.

### Exhibit.java (Експонат)

```
Таблиця: exhibits
┌─────────────┬──────────────┬────────────────────────────────┐
│ Поле Java   │ Колонка в БД │ Опис                           │
├─────────────┼──────────────┼────────────────────────────────┤
│ id          │ id           │ Унікальний номер (авто)        │
│ name        │ name         │ Назва експонату                │
│ year        │ exhibit_year │ Рік створення                  │
│ description │ description  │ Опис                           │
│ category    │ category     │ Категорія (живопис, кераміка…) │
│ author      │ author       │ Автор                          │
│ material    │ material     │ Матеріал                       │
│ dimensions  │ dimensions   │ Розміри                        │
│ condition   │ condition_state│ Стан збереження              │
│ origin      │ origin       │ Походження                     │
│ photoUrl    │ photo_url    │ Посилання на фото              │
└─────────────┴──────────────┴────────────────────────────────┘
```

> **Чому exhibit_year, а не year?**  
> `year` — зарезервоване слово в H2 SQL. Щоб уникнути помилки,  
> використовуємо `@Column(name = "exhibit_year")`.

### User.java (Користувач)

```
Таблиця: app_users  (не "users" — теж зарезервоване слово в H2!)
┌──────────┬──────────┬────────────────────────────────────┐
│ Поле     │ Колонка  │ Опис                               │
├──────────┼──────────┼────────────────────────────────────┤
│ id       │ id       │ Унікальний номер (авто)            │
│ username │ username │ Логін (унікальний)                 │
│ password │ password │ Пароль (зашифрований BCrypt)       │
│ role     │ role     │ ROLE_ADMIN або ROLE_VIEWER          │
│ fullName │ full_name│ Повне ім'я                         │
│ email    │ email    │ Email (унікальний)                 │
└──────────┴──────────┴────────────────────────────────────┘
```

**Важливі анотації Entity:**

| Анотація | Що робить |
|----------|-----------|
| `@Entity` | Позначає що це таблиця БД |
| `@Table(name="...")` | Вказує назву таблиці |
| `@Id` | Первинний ключ |
| `@GeneratedValue` | ID генерується автоматично |
| `@Column(name="...")` | Вказує назву колонки |
| `@Column(unique=true)` | Значення має бути унікальним |

---

## Рівень 2: Repository (Репозиторії)

**Де знаходяться:** `src/main/java/com/museum/repository/`

Repository — це інтерфейс для роботи з базою даних.  
**Тобі не треба писати SQL** — Spring сам генерує запити за назвою методу!

### ExhibitRepository.java

```java
// Spring сам напише SQL: SELECT * FROM exhibits WHERE name LIKE '%keyword%'
List<Exhibit> findByNameContainingIgnoreCase(String keyword);

// SELECT * FROM exhibits WHERE category LIKE '%keyword%'
List<Exhibit> findByCategoryContainingIgnoreCase(String keyword);

// SELECT * FROM exhibits WHERE exhibit_year = ?
List<Exhibit> findByYear(Integer year);

// SELECT * FROM exhibits WHERE author LIKE '%keyword%'
List<Exhibit> findByAuthorContainingIgnoreCase(String keyword);

// SELECT * FROM exhibits ORDER BY exhibit_year ASC
List<Exhibit> findAllByOrderByYearAsc();

// SELECT * FROM exhibits ORDER BY name ASC
List<Exhibit> findAllByOrderByNameAsc();

// SELECT * FROM exhibits ORDER BY category ASC
List<Exhibit> findAllByOrderByCategoryAsc();
```

### UserRepository.java

```java
// Знайти користувача за логіном (для входу)
Optional<User> findByUsername(String username);

// Перевірити чи існує email (для реєстрації)
boolean existsByEmail(String email);

// Перевірити чи існує логін
boolean existsByUsername(String username);
```

**Магія Spring Data JPA:**  
Інтерфейс наслідує `JpaRepository<Exhibit, Long>` —  
це дає безкоштовно: `save()`, `findAll()`, `findById()`, `delete()`, `count()` і ще ~20 методів.

---

## Рівень 3: Service (Сервіси)

**Де знаходяться:** `src/main/java/com/museum/service/`

Service — це "мозок" програми.  
Тут зберігається **бізнес-логіка**: перевірки, обрахунки, правила.

### ExhibitService.java

| Метод | Що робить |
|-------|-----------|
| `getAllExhibits()` | Повертає всі експонати |
| `getExhibitById(id)` | Знаходить один за ID |
| `createExhibit(exhibit)` | Зберігає новий |
| `updateExhibit(id, exhibit)` | Оновлює існуючий |
| `deleteExhibit(id)` | Видаляє |
| `searchByName(keyword)` | Пошук за назвою |
| `searchByCategory(keyword)` | Пошук за категорією |
| `searchByYear(year)` | Пошук за роком |
| `searchByAuthor(keyword)` | Пошук за автором |
| `getSortedBy(field)` | Сортування |
| `getStatistics()` | Збирає статистику |

**Приклад статистики (`getStatistics`):**
```
Повертає Map з полями:
- total: 10 (загальна кількість)
- byCategory: {"Живопис": 3, "Кераміка": 2, ...}
- byCentury: {"XIX": 4, "XX": 6}
- oldest: {назва найстарішого}
- newest: {назва найновішого}
```

### UserService.java

Реалізує `UserDetailsService` — це інтерфейс Spring Security.  
Метод `loadUserByUsername()` викликається **автоматично** при кожному вході.

```
Користувач вводить логін+пароль
       ↓
Spring Security викликає loadUserByUsername(логін)
       ↓
UserService шукає в БД: SELECT * FROM app_users WHERE username = ?
       ↓
Якщо знайдено → перевіряє пароль (BCrypt)
       ↓
Якщо пароль правильний → надає доступ з відповідною роллю
```

---

## Рівень 4: Controller (Контролери)

**Де знаходяться:** `src/main/java/com/museum/controller/`

Controller — це "двері" у програму.  
Він приймає HTTP-запити від браузера і повертає відповіді (JSON або HTML).

### ExhibitController.java

```
@RestController
@RequestMapping("/api/exhibits")
```

Обробляє всі запити до `/api/exhibits/*`

| Метод | URL | Дія |
|-------|-----|-----|
| GET | /api/exhibits | Всі експонати |
| GET | /api/exhibits/{id} | Один за ID |
| POST | /api/exhibits | Створити новий |
| PUT | /api/exhibits/{id} | Оновити |
| DELETE | /api/exhibits/{id} | Видалити |
| GET | /api/exhibits/search?name=... | Пошук |
| GET | /api/exhibits/sort/year | Сортувати |
| GET | /api/exhibits/statistics | Статистика |

### AuthController.java

```
@RestController
@RequestMapping("/api/auth")
```

| Метод | URL | Дія |
|-------|-----|-----|
| GET | /api/auth/me | Хто зараз залогінений |
| POST | /api/auth/register | Реєстрація нового користувача |

### ViewController.java

```
@Controller
```

Одна функція: GET "/" → перенаправляє на `/index.html`

---

## Конфігурація безпеки (SecurityConfig.java)

```
Без входу доступні:
  /login.html, /register.html, /style.css, /script.js
  POST /api/auth/register
  /h2-console/**

Після входу (будь-яка роль):
  GET /api/**  (перегляд)

Тільки ADMIN:
  POST /api/**    (створення)
  PUT /api/**     (редагування)
  DELETE /api/**  (видалення)
```

**BCrypt шифрування:**  
Паролі ніколи не зберігаються у відкритому вигляді!  
`admin123` → `$2a$10$X7jK...` (кожного разу різний хеш)

---

## DataInitializer.java

Запускається **один раз при першому старті** програми.  
Перевіряє: якщо БД порожня → створює тестові дані.

```
Запуск програми
    ↓
DataInitializer.run()
    ↓
userRepository.count() == 0 ?
    → ТАК: створює admin + viewer
    → НІ: нічого не робить

exhibitRepository.count() == 0 ?
    → ТАК: створює 10 тестових експонатів
    → НІ: нічого не робить
```

---

## WelcomeWindow.java (Swing)

Окремий потік GUI — запускається **до** Spring Boot сервера.

```
main() {
  1. UIManager.setLookAndFeel(...)    ← Windows-стиль вікна
  2. SwingUtilities.invokeLater(...)  ← Показати вікно (в GUI-потоці)
  3. SpringApplication.run(...)       ← Запустити сервер (паралельно)
}
```

Коли користувач натискає кнопку:
```
Кнопка натиснута
    ↓
Desktop.getDesktop().browse(URI("http://localhost:8080"))
    ↓
dispose()  ← закрити вікно (сервер продовжує працювати!)
```

---

## Схема потоку даних (повний цикл)

```
Користувач натискає "Додати експонат"
              ↓
    [Браузер] script.js збирає дані форми → POST /api/exhibits
              ↓
    [SecurityConfig] перевіряє: чи залогінений? чи ADMIN?
              ↓
    [ExhibitController] отримує JSON, викликає exhibitService.createExhibit()
              ↓
    [ExhibitService] перевіряє дані, викликає exhibitRepository.save()
              ↓
    [ExhibitRepository] виконує INSERT INTO exhibits (...)
              ↓
    [H2 Database] зберігає в файл museumdb.mv.db
              ↓
    [ExhibitController] повертає збережений об'єкт як JSON
              ↓
    [Браузер] script.js отримує відповідь → оновлює список карток
```

---

## Підсумок

| Рівень | Клас | Відповідальність |
|--------|------|-----------------|
| Entity | Exhibit, User | Структура даних (що зберігаємо) |
| Repository | ExhibitRepository, UserRepository | Як зберігаємо (запити до БД) |
| Service | ExhibitService, UserService | Що робимо з даними (логіка) |
| Controller | ExhibitController, AuthController | Як спілкуємось із браузером (API) |
| Config | SecurityConfig | Хто що може робити |
| Init | DataInitializer | Початкові дані |
| GUI | WelcomeWindow | Вікно при запуску |
