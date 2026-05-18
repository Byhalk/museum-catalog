# Як працює програма — покрокове пояснення

> Детальний розбір кожної функції для розуміння внутрішньої логіки

---

## 1. Запуск програми

### Що відбувається коли ти запускаєш MuseumCatalog?

**Крок 1 — main() запускається**
```java
public static void main(String[] args) throws Exception {
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    ...
}
```
Встановлюється Windows-стиль для вікна (замість стандартного Java-стилю).

**Крок 2 — Swing вікно (WelcomeWindow)**
```java
SwingUtilities.invokeLater(() -> {
    WelcomeWindow вікно = new WelcomeWindow();
    вікно.setVisible(true);
});
```
`invokeLater` — значить "запусти це у GUI-потоці".  
Java має окремий потік для графічного інтерфейсу (EDT — Event Dispatch Thread).  
Якщо не використати `invokeLater`, вікно може зависнути.

**Крок 3 — Spring Boot стартує паралельно**
```java
SpringApplication.run(MuseumCatalogApplication.class, args);
```
Поки вікно показується — сервер вже запускається у фоні.  
Це займає 3-8 секунд (залежить від комп'ютера).

**Крок 4 — DataInitializer запускається автоматично**  
Spring Boot знаходить клас `DataInitializer` (він позначений `@Component`)  
і викликає метод `run()` після старту.  
Якщо БД порожня — заповнює початковими даними.

**Крок 5 — Сервер готовий**  
З'являється повідомлення в консолі:
```
Музейний каталог успішно запущено!
Відкрий браузер: http://localhost:8080
```

---

## 2. Вхід в систему (Authentication)

### Як Spring Security перевіряє логін і пароль?

```
Ти вводиш: admin / admin123
                ↓
Форма відправляє POST /login
                ↓
Spring Security перехоплює запит
                ↓
Викликає UserService.loadUserByUsername("admin")
                ↓
UserService шукає в БД: SELECT * FROM app_users WHERE username = 'admin'
                ↓
Знаходить запис → бере зашифрований пароль з БД
                ↓
BCryptPasswordEncoder.matches("admin123", "$2a$10$XYZ...")
                ↓
Хеші співпадають → ✅ Вхід успішний!
                ↓
Spring створює сесію → зберігає cookie в браузері
                ↓
Перенаправлення на http://localhost:8080/
```

### Чому пароль зашифрований?

BCrypt — це алгоритм хешування паролів.  
Головні властивості:
- **Односторонній:** з хешу не можна отримати пароль
- **Унікальний:** `admin123` → кожен раз різний хеш (через "сіль")
- **Повільний навмисно:** захист від перебору (brute force)

```
admin123  →  $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
admin123  →  $2a$10$X7jK1vB2mR3eF4gH5iJ6...  (інший хеш!)
```

---

## 3. Реєстрація нового користувача

### Покрокова логіка register()

```javascript
// Frontend (script.js / register.html)
// Користувач заповнює форму і натискає "Зареєструватися"

const data = {
    fullName: "Іван Петренко",
    email: "ivan@ukr.net",
    username: "ivan123",
    password: "mypass",
    confirmPassword: "mypass"
};
fetch('/api/auth/register', { method: 'POST', body: JSON.stringify(data) });
```

```java
// Backend (AuthController.java → UserService логіка)

// Перевірка 1: чи всі поля заповнені?
if (fullName.isEmpty() || email.isEmpty() || ...) → 400 "Заповніть всі поля"

// Перевірка 2: чи пароль достатньо довгий?
if (password.length() < 6) → 400 "Пароль має бути мінімум 6 символів"

// Перевірка 3: чи паролі співпадають?
if (!password.equals(confirmPassword)) → 400 "Паролі не співпадають"

// Перевірка 4: чи email вже використовується?
if (userRepository.existsByEmail(email)) → 400 "Email вже використовується"

// Перевірка 5: чи логін вже зайнятий?
if (userRepository.existsByUsername(username)) → 400 "Логін вже зайнятий"

// Все OK → зберігаємо користувача
User user = new User();
user.setPassword(passwordEncoder.encode(password)); // Шифруємо!
user.setRole("ROLE_VIEWER"); // Нові користувачі — тільки переглядачі
userRepository.save(user);

return 200 "Реєстрація успішна!"
```

---

## 4. Завантаження головної сторінки

### Що відбувається коли відкриваєш http://localhost:8080?

**Крок 1:** Браузер робить `GET /`

**Крок 2:** Spring Security перевіряє — ти залогінений?
- НІ → перенаправляє на `/login.html`
- ТАК → продовжує

**Крок 3:** `ViewController.java` обробляє GET `/`:
```java
@GetMapping("/")
public String home() {
    return "forward:/index.html"; // Відкриваємо index.html
}
```

**Крок 4:** Браузер отримує `index.html` і починає виконувати `script.js`

**Крок 5:** `script.js` одразу робить кілька запитів:
```javascript
loadCurrentUser();    // GET /api/auth/me → хто я?
loadStatistics();     // GET /api/exhibits/statistics → статистика
loadAllExhibits();    // GET /api/exhibits → всі експонати
```

**Крок 6:** Визначення ролі:
```javascript
async function loadCurrentUser() {
    const data = await apiFetch('/api/auth/me');
    поточнаРоль = data.role; // "ROLE_ADMIN" або "ROLE_VIEWER"
    applyRoleUI();           // Застосувати обмеження інтерфейсу
}

function applyRoleUI() {
    if (поточнаРоль !== 'ROLE_ADMIN') {
        document.body.classList.add('viewer-mode');
        // CSS ховає всі .admin-only елементи!
    }
}
```

**Крок 7:** Рендеринг карток:
```javascript
function renderCard(exhibit) {
    return `
        <div class="card">
            <h3>${exhibit.name}</h3>
            <p>${exhibit.year} р. · ${exhibit.category}</p>
            <!-- Кнопки видимі тільки адміну -->
            <button class="admin-only" onclick="editExhibit(${exhibit.id})">✏️</button>
            <button class="admin-only" onclick="deleteExhibit(${exhibit.id})">🗑️</button>
        </div>
    `;
}
```

---

## 5. Пошук

### Як працює пошук за назвою?

```javascript
// Frontend: користувач вводить "мадон" і натискає Enter
async function search() {
    const query = document.getElementById('searchName').value;
    const data = await apiFetch(`/api/exhibits/search?name=${query}`);
    renderExhibits(data);
}
```

```java
// ExhibitController.java
@GetMapping("/search")
public List<Exhibit> search(@RequestParam(required=false) String name, ...) {
    if (name != null) return exhibitService.searchByName(name);
    ...
}

// ExhibitService.java
public List<Exhibit> searchByName(String keyword) {
    return exhibitRepository.findByNameContainingIgnoreCase(keyword);
}
```

```sql
-- Що виконується в H2:
SELECT * FROM exhibits
WHERE LOWER(name) LIKE LOWER('%мадон%')
-- Знаходить: "Мадонна з немовлям" ✅
```

**`IgnoreCase`** означає, що `мадон`, `МАДОН`, `Мадон` — дадуть однаковий результат.

---

## 6. Додавання/Редагування експонату

### Повний цикл додавання

```javascript
// 1. Відкриваємо модальне вікно (форму)
function showAddForm() {
    поточнийId = null; // null = новий, число = редагування
    document.getElementById('modal').style.display = 'flex';
}

// 2. Користувач заповнює форму і натискає "Зберегти"
async function saveExhibit() {
    const exhibit = {
        name: document.getElementById('name').value,
        year: parseInt(document.getElementById('year').value),
        // ... інші поля
    };

    if (поточнийId) {
        // Редагування існуючого
        await apiFetch(`/api/exhibits/${поточнийId}`, 'PUT', exhibit);
    } else {
        // Додавання нового
        await apiFetch('/api/exhibits', 'POST', exhibit);
    }

    closeModal();
    loadAllExhibits(); // Оновлюємо список
}
```

```java
// ExhibitController.java
@PostMapping
public Exhibit create(@RequestBody Exhibit exhibit) {
    return exhibitService.createExhibit(exhibit);
}

// ExhibitService.java
public Exhibit createExhibit(Exhibit exhibit) {
    return exhibitRepository.save(exhibit);
    // Hibernate виконає: INSERT INTO exhibits (...) VALUES (...)
}
```

---

## 7. Видалення

### Чому видалення захищене подвійно?

**Перший захист — UI:**  
Кнопка "Видалити" має клас `admin-only`.  
Якщо роль VIEWER — кнопка прихована через CSS.

**Другий захист — API:**  
Навіть якщо хтось відправить `DELETE /api/exhibits/1` вручну —  
Spring Security перевірить: `hasAuthority("ROLE_ADMIN")`.  
VIEWER отримає `403 Forbidden`.

```javascript
// Frontend (перший рівень захисту)
async function deleteExhibit(id) {
    if (!confirm('Видалити цей експонат?')) return; // Підтвердження
    await apiFetch(`/api/exhibits/${id}`, 'DELETE');
    loadAllExhibits();
}
```

```java
// Backend (другий рівень захисту)
@DeleteMapping("/{id}")
public ResponseEntity<?> delete(@PathVariable Long id) {
    // До сюди дійдуть тільки ADMIN (SecurityConfig це гарантує)
    exhibitService.deleteExhibit(id);
    return ResponseEntity.ok(Map.of("message", "Видалено"));
}
```

---

## 8. Статистика

### Як рахується статистика?

```java
public Map<String, Object> getStatistics() {
    List<Exhibit> all = exhibitRepository.findAll();
    Map<String, Object> stats = new HashMap<>();

    // Загальна кількість
    stats.put("total", all.size());

    // По категоріях (групуємо потоком Java)
    Map<String, Long> byCategory = all.stream()
        .collect(Collectors.groupingBy(
            e -> e.getCategory() != null ? e.getCategory() : "Без категорії",
            Collectors.counting()
        ));
    stats.put("byCategory", byCategory);

    // По сторіччях
    Map<String, Long> byCentury = all.stream()
        .filter(e -> e.getYear() != null)
        .collect(Collectors.groupingBy(
            e -> romanCentury(e.getYear()), // 1876 → "XIX"
            Collectors.counting()
        ));
    stats.put("byCentury", byCentury);

    // Найстаріший і найновіший
    all.stream().min(Comparator.comparing(Exhibit::getYear))
       .ifPresent(e -> stats.put("oldest", e));
    all.stream().max(Comparator.comparing(Exhibit::getYear))
       .ifPresent(e -> stats.put("newest", e));

    return stats;
}
```

**Що таке Java Stream?**  
Це зручний спосіб обробляти колекції:
```java
all.stream()           // Відкриваємо потік
   .filter(...)        // Фільтруємо
   .collect(...)       // Збираємо результат
```
Аналог: SQL `WHERE` і `GROUP BY`.

---

## 9. Збереження даних між перезапусками

### Чому дані не зникають?

У `application.properties`:
```properties
spring.datasource.url=jdbc:h2:file:${user.home}/MuseumCatalog/museumdb
```

- `file:` — означає файлова база (не in-memory!)
- `${user.home}` — автоматично замінюється на `C:\Users\ТвоєІм'я`
- `museumdb` — назва файлу бази даних

Файл `museumdb.mv.db` зберігається на диску і не видаляється при зупинці.

```properties
spring.jpa.hibernate.ddl-auto=update
```

`update` — таблиці **оновлюються** при старті (нові колонки додаються),  
але існуючі дані **не видаляються**.

---

## 10. apiFetch — головна функція JavaScript

```javascript
async function apiFetch(url, method = 'GET', body = null) {
    const options = {
        method,
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include', // Відправляти cookies (для авторизації)
    };

    if (body) options.body = JSON.stringify(body);

    const response = await fetch(url, options);

    // Якщо не авторизований → на сторінку входу
    if (response.status === 401 || response.status === 403) {
        window.location.href = '/login.html';
        return;
    }

    return response.json();
}
```

**`async/await`** — сучасний спосіб роботи з асинхронним кодом.  
`await fetch(...)` — чекаємо поки сервер відповість, не блокуючи браузер.

**`credentials: 'include'`** — дуже важливо!  
Без цього браузер не відправить cookie авторизації → кожен запит буде 401.

---

## Підсумок: ключові концепції

| Концепція | Де використовується | Навіщо |
|-----------|--------------------|---------| 
| `@SpringBootApplication` | MuseumCatalogApplication | Запускає весь Spring Boot |
| `@Entity` | Exhibit, User | Пов'язує клас з таблицею БД |
| `@Repository` | ExhibitRepository | Маркер для Spring Data |
| `@Service` | ExhibitService | Маркер для бізнес-логіки |
| `@RestController` | ExhibitController | Обробляє HTTP, повертає JSON |
| `@Autowired` | Скрізь | Автоматичне підключення залежностей |
| `BCryptPasswordEncoder` | SecurityConfig | Шифрування паролів |
| `UserDetailsService` | UserService | Інтеграція з Spring Security |
| `JpaRepository` | ExhibitRepository | Готові методи для БД |
| `async/await` | script.js | Асинхронні запити до API |
