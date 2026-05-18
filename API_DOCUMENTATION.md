# REST API Документація

> Всі endpoint-и (точки доступу) програми з прикладами

---

## Загальна інформація

```
Базова URL:    http://localhost:8080
Формат даних:  JSON
Авторизація:   Session Cookie (через форму входу)
```

**Коди відповідей HTTP:**

| Код | Що означає |
|-----|-----------|
| 200 | OK — запит успішний |
| 201 | Created — ресурс створено |
| 400 | Bad Request — помилка в запиті |
| 401 | Unauthorized — потрібно увійти |
| 403 | Forbidden — недостатньо прав |
| 404 | Not Found — не знайдено |
| 500 | Internal Server Error — помилка сервера |

---

## 1. Авторизація

### Вхід в систему

```
POST /login
Content-Type: application/x-www-form-urlencoded
```

**Тіло запиту:**
```
username=admin&password=admin123
```

**Результат:**  
Успішний вхід → перенаправлення на `/`  
Невдалий вхід → перенаправлення на `/login.html?error=true`

---

### Вихід з системи

```
POST /logout
```

**Результат:**  
Перенаправлення на `/login.html?logout=true`

---

### Реєстрація нового користувача

```
POST /api/auth/register
Content-Type: application/json
Доступ: Без авторизації
```

**Тіло запиту:**
```json
{
  "fullName": "Іван Петренко",
  "email": "ivan@example.com",
  "username": "ivan123",
  "password": "mypassword",
  "confirmPassword": "mypassword"
}
```

**Успішна відповідь (200):**
```json
{
  "message": "Реєстрація успішна! Тепер можете увійти."
}
```

**Помилки (400):**
```json
{ "error": "Заповніть всі поля" }
{ "error": "Пароль має бути мінімум 6 символів" }
{ "error": "Паролі не співпадають" }
{ "error": "Email вже використовується" }
{ "error": "Логін вже зайнятий" }
```

---

### Інформація про поточного користувача

```
GET /api/auth/me
Доступ: Авторизований користувач
```

**Відповідь (200):**
```json
{
  "username": "admin",
  "role": "ROLE_ADMIN",
  "fullName": "Адміністратор музею",
  "email": null
}
```

---

## 2. Експонати (Exhibits)

### Отримати всі експонати

```
GET /api/exhibits
Доступ: Авторизований користувач
```

**Відповідь (200):**
```json
[
  {
    "id": 1,
    "name": "Мадонна з немовлям",
    "year": 1876,
    "description": "Ікона у візантійському стилі...",
    "category": "Живопис",
    "author": "Невідомий майстер",
    "material": "Дерево, темпера",
    "dimensions": "45×32 см",
    "condition": "Добрий",
    "origin": "Закарпатська область",
    "photoUrl": null
  },
  {
    "id": 2,
    "name": "Гуцульський кухоль",
    ...
  }
]
```

---

### Отримати один експонат за ID

```
GET /api/exhibits/{id}
Доступ: Авторизований користувач
```

**Приклад:**
```
GET /api/exhibits/1
```

**Відповідь (200):**
```json
{
  "id": 1,
  "name": "Мадонна з немовлям",
  "year": 1876,
  "category": "Живопис",
  ...
}
```

**Якщо не знайдено (404):**
```json
{
  "error": "Експонат не знайдений"
}
```

---

### Додати новий експонат

```
POST /api/exhibits
Content-Type: application/json
Доступ: Тільки ADMIN
```

**Тіло запиту:**
```json
{
  "name": "Срібна фібула",
  "year": 450,
  "description": "Прикраса епохи великого переселення народів",
  "category": "Ювелірні вироби",
  "author": "Невідомий майстер",
  "material": "Срібло",
  "dimensions": "8×4 см",
  "condition": "Задовільний",
  "origin": "Берегівський район"
}
```

**Відповідь (200) — повертає збережений об'єкт:**
```json
{
  "id": 11,
  "name": "Срібна фібула",
  "year": 450,
  "category": "Ювелірні вироби",
  ...
}
```

---

### Оновити експонат

```
PUT /api/exhibits/{id}
Content-Type: application/json
Доступ: Тільки ADMIN
```

**Приклад:**
```
PUT /api/exhibits/11
```

**Тіло запиту** (можна передати тільки змінені поля):
```json
{
  "name": "Срібна фібула V ст.",
  "year": 450,
  "condition": "Добрий"
}
```

**Відповідь (200):**
```json
{
  "id": 11,
  "name": "Срібна фібула V ст.",
  "year": 450,
  "condition": "Добрий",
  ...
}
```

---

### Видалити експонат

```
DELETE /api/exhibits/{id}
Доступ: Тільки ADMIN
```

**Приклад:**
```
DELETE /api/exhibits/11
```

**Відповідь (200):**
```json
{
  "message": "Видалено"
}
```

---

## 3. Пошук

### Пошук за назвою

```
GET /api/exhibits/search?name={keyword}
Доступ: Авторизований користувач
```

**Приклад:**
```
GET /api/exhibits/search?name=мадонна
```

**Відповідь (200):**
```json
[
  {
    "id": 1,
    "name": "Мадонна з немовлям",
    ...
  }
]
```

Пошук **не чутливий до регістру**: `мадонна`, `Мадонна`, `МАДОННА` — однаковий результат.

---

### Пошук за категорією

```
GET /api/exhibits/search?category={keyword}
Доступ: Авторизований користувач
```

**Приклад:**
```
GET /api/exhibits/search?category=живопис
```

---

### Пошук за роком

```
GET /api/exhibits/search?year={year}
Доступ: Авторизований користувач
```

**Приклад:**
```
GET /api/exhibits/search?year=1876
```

---

### Пошук за автором

```
GET /api/exhibits/search?author={keyword}
Доступ: Авторизований користувач
```

**Приклад:**
```
GET /api/exhibits/search?author=невідомий
```

---

## 4. Сортування

### Сортувати за роком (від найстарішого)

```
GET /api/exhibits/sort/year
Доступ: Авторизований користувач
```

**Відповідь:** Список експонатів, відсортованих за роком (ASC)

---

### Сортувати за назвою (А → Я)

```
GET /api/exhibits/sort/name
```

---

### Сортувати за категорією (А → Я)

```
GET /api/exhibits/sort/category
```

---

## 5. Статистика

```
GET /api/exhibits/statistics
Доступ: Авторизований користувач
```

**Відповідь (200):**
```json
{
  "total": 10,
  "byCategory": {
    "Живопис": 3,
    "Кераміка": 2,
    "Зброя": 1,
    "Документи": 1,
    "Тканина": 1,
    "Ювелірні вироби": 1,
    "Скульптура": 1
  },
  "byCentury": {
    "V": 1,
    "XVIII": 1,
    "XIX": 5,
    "XX": 3
  },
  "oldest": {
    "id": 5,
    "name": "Срібна фібула",
    "year": 450,
    ...
  },
  "newest": {
    "id": 7,
    "name": "Прапор УНР",
    "year": 1918,
    ...
  }
}
```

---

## 6. H2 Консоль (база даних)

```
GET /h2-console
Доступ: Авторизований користувач (будь-яка роль)
```

Веб-інтерфейс для прямої роботи з базою даних.

**Налаштування підключення:**
```
Driver Class: org.h2.Driver
JDBC URL:     jdbc:h2:file:C:/Users/ТвоєІм'я/MuseumCatalog/museumdb
User Name:    sa
Password:     (порожньо)
```

**Корисні SQL запити:**
```sql
-- Переглянути всі експонати
SELECT * FROM EXHIBITS;

-- Переглянути всіх користувачів
SELECT * FROM APP_USERS;

-- Кількість експонатів по категоріях
SELECT CATEGORY, COUNT(*) AS КІЛЬКІСТЬ
FROM EXHIBITS
GROUP BY CATEGORY
ORDER BY КІЛЬКІСТЬ DESC;

-- Найстаріший експонат
SELECT * FROM EXHIBITS ORDER BY EXHIBIT_YEAR ASC LIMIT 1;

-- Пошук за роком
SELECT * FROM EXHIBITS WHERE EXHIBIT_YEAR > 1800;
```

---

## Таблиця доступу до endpoints

| Endpoint | Метод | Без входу | VIEWER | ADMIN |
|----------|-------|-----------|--------|-------|
| /login.html | GET | ✅ | ✅ | ✅ |
| /register.html | GET | ✅ | ✅ | ✅ |
| /api/auth/register | POST | ✅ | ✅ | ✅ |
| /api/auth/me | GET | ❌ | ✅ | ✅ |
| /api/exhibits | GET | ❌ | ✅ | ✅ |
| /api/exhibits/{id} | GET | ❌ | ✅ | ✅ |
| /api/exhibits/search | GET | ❌ | ✅ | ✅ |
| /api/exhibits/sort | GET | ❌ | ✅ | ✅ |
| /api/exhibits/statistics | GET | ❌ | ✅ | ✅ |
| /api/exhibits | POST | ❌ | ❌ | ✅ |
| /api/exhibits/{id} | PUT | ❌ | ❌ | ✅ |
| /api/exhibits/{id} | DELETE | ❌ | ❌ | ✅ |
| /h2-console | GET | ❌ | ✅ | ✅ |
