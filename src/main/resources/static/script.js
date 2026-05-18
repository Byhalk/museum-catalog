/**
 * script.js — JavaScript для Каталогу-Архіву Закарпатського музею
 *
 * Як це працює:
 *   1. Сторінка завантажується
 *   2. init() → завантажує дані з сервера (REST API)
 *   3. renderExhibits() → будує HTML картки
 *   4. Натискання кнопок → виклики API → оновлення відображення
 */

'use strict';

// ════════════════════════════════════════════════════
//   КОНСТАНТИ ТА СТАН
// ════════════════════════════════════════════════════

const API = '/api/exhibits'; // Базова адреса API

// Стан програми
let поточніЕкспонати = [];   // Список що зараз відображається (капібара теж)
let режимРедагування = null;  // null = додавання, число = редагування за ID
let поточнеСортування = 'default'; // Поточне сортування
let поточнаРоль = null;       // ROLE_ADMIN або ROLE_VIEWER

// ════════════════════════════════════════════════════
//   ІНІЦІАЛІЗАЦІЯ (запускається при завантаженні сторінки)
// ════════════════════════════════════════════════════

document.addEventListener('DOMContentLoaded', init);

async function init() {
    // Підписуємось на Enter в полях пошуку
    ['searchName', 'searchCategory', 'searchYear', 'searchAuthor'].forEach(id => {
        document.getElementById(id).addEventListener('keydown', e => {
            if (e.key === 'Enter') performSearch();
        });
    });

    // Закриття модалів клавішею Escape
    document.addEventListener('keydown', e => {
        if (e.key === 'Escape') closeAllModals();
    });

    // Спочатку завантажуємо поточного користувача, потім дані
    await loadCurrentUser();
    await loadExhibits();
    await loadStatistics();
}

// ════════════════════════════════════════════════════
//   ПОТОЧНИЙ КОРИСТУВАЧ ТА РОЛІ
// ════════════════════════════════════════════════════

/** Завантажити інформацію про залогіненого користувача */
async function loadCurrentUser() {
    try {
        const відповідь = await fetch('/api/auth/me');

        // Якщо не авторизований — перекидаємо на логін
        if (відповідь.status === 401 || відповідь.status === 403) {
            window.location.href = '/login.html';
            return;
        }

        const user = await відповідь.json();
        поточнаРоль = user.role; // ROLE_ADMIN або ROLE_VIEWER

        // Відображаємо ім'я користувача
        setEl('userFullName', user.fullName || user.username);

        // Відображаємо бейдж ролі
        const бейдж = document.getElementById('userRoleBadge');
        if (бейдж) {
            if (поточнаРоль === 'ROLE_ADMIN') {
                бейдж.textContent = '👑 АДМІН';
                бейдж.className = 'user-role-badge role-admin';
            } else {
                бейдж.textContent = '👁️ ГЛЯДАЧ';
                бейдж.className = 'user-role-badge role-viewer';
            }
        }

        // Застосовуємо обмеження інтерфейсу для переглядача
        applyRoleUI();

    } catch (e) {
        // При помилці мережі — на логін
        window.location.href = '/login.html';
    }
}

/**
 * Якщо роль = ROLE_VIEWER → ховаємо всі елементи з класом admin-only.
 * CSS: body.viewer-mode .admin-only { display: none }
 */
function applyRoleUI() {
    if (поточнаРоль !== 'ROLE_ADMIN') {
        document.body.classList.add('viewer-mode');
    }
}

// ════════════════════════════════════════════════════
//   ЗАПИТИ ДО API (HTTP-запити до сервера)
// ════════════════════════════════════════════════════

/**
 * Універсальна функція для запитів до API.
 * fetch() — вбудована функція браузера для HTTP-запитів.
 * async/await — сучасний спосіб обробки асинхронних операцій.
 */
async function apiFetch(path, options = {}) {
    try {
        const відповідь = await fetch(API + path, {
            headers: { 'Content-Type': 'application/json' },
            ...options
        });

        if (!відповідь.ok) {
            throw new Error(`Помилка сервера: ${відповідь.status}`);
        }

        // DELETE повертає порожнє тіло — повертаємо null
        if (відповідь.status === 200 && відповідь.headers.get('content-length') === '0') {
            return null;
        }

        // Парсимо JSON або повертаємо null
        const text = await відповідь.text();
        return text ? JSON.parse(text) : null;

    } catch (помилка) {
        console.error('Помилка API:', помилка);
        showToast('Помилка з\'єднання з сервером', 'error');
        throw помилка;
    }
}

// ════════════════════════════════════════════════════
//   ЗАВАНТАЖЕННЯ ТА ВІДОБРАЖЕННЯ ДАНИХ
// ════════════════════════════════════════════════════

/** Завантажити і відобразити всі експонати */
async function loadExhibits() {
    showLoadingState();
    try {
        const дані = await apiFetch('');
        поточніЕкспонати = дані;
        renderExhibits(дані);
    } catch (e) {
        showErrorState();
    }
}

/** Завантажити і відобразити статистику */
async function loadStatistics() {
    try {
        const stats = await apiFetch('/statistics');
        renderStatistics(stats);
    } catch (e) {
        // Ігноруємо помилки статистики — не критично
    }
}

/**
 * Відобразити список експонатів у вигляді карток.
 * @param {Array} список - масив об'єктів Exhibit
 */
function renderExhibits(список) {
    const сітка = document.getElementById('exhibitsGrid');
    const інфо = document.getElementById('resultsInfo');

    // Оновлюємо лічильник
    інфо.textContent = список.length === 0
        ? 'Нічого не знайдено'
        : `Знайдено: ${список.length} ${відмінок(список.length, 'експонат', 'експонати', 'експонатів')}`;

    // Якщо нічого немає
    if (список.length === 0) {
        сітка.innerHTML = `
            <div class="no-results">
                <div class="no-results-icon">🔍</div>
                <h3>Нічого не знайдено</h3>
                <p>Спробуйте змінити параметри пошуку</p>
            </div>`;
        return;
    }

    // Будуємо HTML для кожної картки
    сітка.innerHTML = список.map(renderCard).join('');
}

/**
 * Генерує HTML для однієї картки експонату.
 * Template literals (``) — зручний спосіб вставляти змінні в рядок.
 */
function renderCard(е) {
    const маєФото = е.photoUrl && е.photoUrl.trim() !== '';
    const короткийОпис = truncateText(е.description, 90);

    return `
        <div class="exhibit-card" onclick="showDetailModal(${е.id})" title="Натисни для деталей">
            <div class="card-photo">
                ${маєФото
                    ? `<img src="${е.photoUrl}" alt="${escapeHtml(е.name)}"
                           onerror="this.style.display='none'; this.nextElementSibling.style.display='flex'"
                           loading="lazy">
                       <div class="photo-placeholder" style="display:none">
                           <span class="placeholder-icon">🖼️</span>
                           <span class="placeholder-text">${escapeHtml(е.category || 'Експонат')}</span>
                       </div>`
                    : `<div class="photo-placeholder">
                           <span class="placeholder-icon">🖼️</span>
                           <span class="placeholder-text">${escapeHtml(е.category || 'Експонат')}</span>
                       </div>`
                }
            </div>

            <div class="card-body">
                <div class="card-year">${е.year ? е.year + ' р.' : '—'}</div>
                <h3 class="card-title">${escapeHtml(е.name)}</h3>
                <span class="card-category">${escapeHtml(е.category || 'Без категорії')}</span>
                ${е.author ? `<p class="card-author">👤 ${escapeHtml(е.author)}</p>` : ''}
                ${короткийОпис ? `<p class="card-desc">${escapeHtml(короткийОпис)}</p>` : ''}
            </div>

            <div class="card-actions" onclick="event.stopPropagation()">
                <button class="btn btn-sm btn-info" onclick="showDetailModal(${е.id})">👁️ Деталі</button>
                <button class="btn btn-sm btn-edit admin-only" onclick="openEditModal(${е.id})">✏️ Редагувати</button>
                <button class="btn btn-sm btn-danger admin-only" onclick="confirmDelete(${е.id}, '${escapeJs(е.name)}')">🗑️</button>
            </div>
        </div>
    `;
}

/** Відобразити статистику у верхньому блоці */
function renderStatistics(stats) {
    // Загальна кількість
    const загалом = stats.total || 0;
    setEl('statTotal', загалом);
    setEl('totalCount', загалом);

    // Кількість категорій
    setEl('statCategories', stats.categoriesCount || 0);

    // Найстаріший
    if (stats.oldest) {
        const частини = stats.oldest.split(' (');
        setEl('statOldest', частини[0] || stats.oldest);
    }

    // Найновіший
    if (stats.newest) {
        const частини = stats.newest.split(' (');
        setEl('statNewest', частини[0] || stats.newest);
    }
}

// ════════════════════════════════════════════════════
//   ПОШУК
// ════════════════════════════════════════════════════

/** Виконати пошук з поточними параметрами */
async function performSearch() {
    const назва     = document.getElementById('searchName').value.trim();
    const категорія = document.getElementById('searchCategory').value.trim();
    const рік       = document.getElementById('searchYear').value.trim();
    const автор     = document.getElementById('searchAuthor').value.trim();

    // Якщо все порожньо — завантажуємо всі
    if (!назва && !категорія && !рік && !автор) {
        await loadExhibits();
        return;
    }

    // Формуємо рядок запиту
    let params = new URLSearchParams();
    if (назва)     params.set('name', назва);
    if (категорія) params.set('category', категорія);
    if (рік)       params.set('year', рік);
    if (автор)     params.set('author', автор);

    showLoadingState();
    try {
        const результат = await apiFetch(`/search?${params.toString()}`);
        поточніЕкспонати = результат;
        renderExhibits(результат);
        // Скидаємо підсвітку сортування
        setActiveSortButton('default');
    } catch (e) {
        showErrorState();
    }
}

/** Очистити поля пошуку і завантажити всі */
async function clearSearch() {
    document.getElementById('searchName').value = '';
    document.getElementById('searchCategory').value = '';
    document.getElementById('searchYear').value = '';
    document.getElementById('searchAuthor').value = '';
    поточнеСортування = 'default';
    setActiveSortButton('default');
    await loadExhibits();
}

// ════════════════════════════════════════════════════
//   СОРТУВАННЯ
// ════════════════════════════════════════════════════

/** Сортувати за полем: 'year', 'name', 'category', або 'default' */
async function sortBy(поле) {
    поточнеСортування = поле;
    setActiveSortButton(поле);

    showLoadingState();
    try {
        let дані;
        if (поле === 'default') {
            дані = await apiFetch('');
        } else {
            дані = await apiFetch(`/sort/${поле}`);
        }
        поточніЕкспонати = дані;
        renderExhibits(дані);
    } catch (e) {
        showErrorState();
    }
}

/** Підсвітити активну кнопку сортування */
function setActiveSortButton(поле) {
    document.querySelectorAll('.btn-sort').forEach(btn => btn.classList.remove('active'));
    const активна = document.getElementById(`sort-${поле}`);
    if (активна) активна.classList.add('active');
}

// ════════════════════════════════════════════════════
//   ПЕРЕГЛЯД ДЕТАЛЕЙ
// ════════════════════════════════════════════════════

/** Показати модальне вікно з детальною інформацією */
async function showDetailModal(id) {
    try {
        const е = await apiFetch(`/${id}`);
        if (!е) return;

        // Заголовок
        document.getElementById('detailTitle').textContent = е.name;

        // Кнопка "Редагувати" в футері деталей
        document.getElementById('detailEditBtn').onclick = () => {
            closeModal('detailModal');
            openEditModal(id);
        };

        // Наповнюємо тіло модалу
        const маєФото = е.photoUrl && е.photoUrl.trim() !== '';
        document.getElementById('detailBody').innerHTML = `
            ${маєФото
                ? `<img class="detail-photo" src="${е.photoUrl}"
                        alt="${escapeHtml(е.name)}"
                        onerror="this.outerHTML='<div class=\\'detail-photo-placeholder\\'><span>🖼️</span><p>Фото недоступне</p></div>'">`
                : `<div class="detail-photo-placeholder">
                        <span>🖼️</span>
                        <p>Фото відсутнє</p>
                   </div>`
            }

            <span class="detail-badge">🏷️ ${escapeHtml(е.category || 'Без категорії')}</span>

            <div class="detail-grid">
                <div class="detail-field">
                    <span class="detail-label">📅 Рік</span>
                    <span class="detail-value">${е.year ? е.year + ' р.' : 'Невідомо'}</span>
                </div>
                <div class="detail-field">
                    <span class="detail-label">👤 Автор / Майстер</span>
                    <span class="detail-value">${escapeHtml(е.author || 'Невідомо')}</span>
                </div>
                <div class="detail-field">
                    <span class="detail-label">🧱 Матеріал</span>
                    <span class="detail-value">${escapeHtml(е.material || '—')}</span>
                </div>
                <div class="detail-field">
                    <span class="detail-label">📐 Розміри</span>
                    <span class="detail-value">${escapeHtml(е.dimensions || '—')}</span>
                </div>
                <div class="detail-field">
                    <span class="detail-label">✅ Стан</span>
                    <span class="detail-value">${escapeHtml(е.condition || '—')}</span>
                </div>
                <div class="detail-field">
                    <span class="detail-label">📍 Місце походження</span>
                    <span class="detail-value">${escapeHtml(е.origin || '—')}</span>
                </div>
                ${е.photoUrl ? `
                <div class="detail-field full-width">
                    <span class="detail-label">🔗 Посилання на фото</span>
                    <span class="detail-value" style="word-break:break-all;font-size:0.78rem">
                        <a href="${е.photoUrl}" target="_blank" style="color:var(--primary)">
                            ${е.photoUrl}
                        </a>
                    </span>
                </div>` : ''}
                <div class="detail-field full-width">
                    <span class="detail-label">📝 Опис</span>
                    <div class="detail-desc">${escapeHtml(е.description || 'Опис відсутній')}</div>
                </div>
            </div>
        `;

        openModal('detailModal');
    } catch (e) {
        showToast('Не вдалося завантажити дані', 'error');
    }
}

// ════════════════════════════════════════════════════
//   ФОРМА ДОДАВАННЯ / РЕДАГУВАННЯ
// ════════════════════════════════════════════════════

/** Відкрити форму для ДОДАВАННЯ нового експонату */
function openAddModal() {
    режимРедагування = null;
    document.getElementById('formTitle').textContent = '➕ Додати новий експонат';
    clearForm();
    openModal('formModal');
}

/** Відкрити форму для РЕДАГУВАННЯ існуючого */
async function openEditModal(id) {
    try {
        const е = await apiFetch(`/${id}`);
        if (!е) return;

        режимРедагування = id;
        document.getElementById('formTitle').textContent = '✏️ Редагувати: ' + е.name;

        // Заповнюємо форму поточними даними
        document.getElementById('formName').value        = е.name        || '';
        document.getElementById('formYear').value        = е.year        || '';
        document.getElementById('formCategory').value   = е.category    || '';
        document.getElementById('formAuthor').value     = е.author      || '';
        document.getElementById('formMaterial').value   = е.material    || '';
        document.getElementById('formDimensions').value = е.dimensions  || '';
        document.getElementById('formCondition').value  = е.condition   || '';
        document.getElementById('formOrigin').value     = е.origin      || '';
        document.getElementById('formPhotoUrl').value   = е.photoUrl    || '';
        document.getElementById('formDescription').value = е.description || '';

        openModal('formModal');
    } catch (e) {
        showToast('Не вдалося завантажити дані', 'error');
    }
}

/** Зберегти експонат (додати або оновити) */
async function saveExhibit() {
    // Валідація
    const назва = document.getElementById('formName').value.trim();
    const рік   = document.getElementById('formYear').value;

    if (!назва) {
        showToast('Введіть назву експонату!', 'error');
        document.getElementById('formName').focus();
        return;
    }
    if (!рік) {
        showToast('Введіть рік!', 'error');
        document.getElementById('formYear').focus();
        return;
    }

    // Збираємо дані з форми в об'єкт
    const дані = {
        name:        назва,
        year:        parseInt(рік),
        category:    document.getElementById('formCategory').value.trim()   || null,
        author:      document.getElementById('formAuthor').value.trim()     || null,
        material:    document.getElementById('formMaterial').value.trim()   || null,
        dimensions:  document.getElementById('formDimensions').value.trim() || null,
        condition:   document.getElementById('formCondition').value         || null,
        origin:      document.getElementById('formOrigin').value.trim()     || null,
        photoUrl:    document.getElementById('formPhotoUrl').value.trim()   || null,
        description: document.getElementById('formDescription').value.trim() || null
    };

    try {
        if (режимРедагування === null) {
            // ДОДАВАННЯ: POST запит
            await apiFetch('', {
                method: 'POST',
                body: JSON.stringify(дані)
            });
            showToast('✅ Експонат успішно додано!', 'success');
        } else {
            // РЕДАГУВАННЯ: PUT запит
            await apiFetch(`/${режимРедагування}`, {
                method: 'PUT',
                body: JSON.stringify(дані)
            });
            showToast('✅ Зміни збережено!', 'success');
        }

        closeModal('formModal');
        await loadExhibits();    // Оновлюємо список
        await loadStatistics();  // Оновлюємо статистику
    } catch (e) {
        showToast('Помилка при збереженні', 'error');
    }
}

// ════════════════════════════════════════════════════
//   ВИДАЛЕННЯ
// ════════════════════════════════════════════════════

/** Запитати підтвердження і видалити */
async function confirmDelete(id, назва) {
    // Стандартне вікно підтвердження браузера
    const підтверджено = confirm(
        `⚠️ Ви впевнені що хочете видалити:\n"${назва}"?\n\nЦю дію неможливо скасувати.`
    );

    if (!підтверджено) return;

    try {
        await apiFetch(`/${id}`, { method: 'DELETE' });
        showToast('🗑️ Експонат видалено', 'info');
        await loadExhibits();
        await loadStatistics();
    } catch (e) {
        showToast('Помилка при видаленні', 'error');
    }
}

// ════════════════════════════════════════════════════
//   МОДАЛЬНІ ВІКНА
// ════════════════════════════════════════════════════

function openModal(ід) {
    document.getElementById(ід).classList.add('open');
    document.body.style.overflow = 'hidden'; // Блокуємо скрол фону
}

function closeModal(ід) {
    document.getElementById(ід).classList.remove('open');
    document.body.style.overflow = '';
}

function closeAllModals() {
    document.querySelectorAll('.modal-overlay').forEach(m => m.classList.remove('open'));
    document.body.style.overflow = '';
}

/** Закрити якщо клікнули на тло (overlay), а не саме вікно */
function closeModalOnOverlay(подія, ід) {
    if (подія.target.classList.contains('modal-overlay')) {
        closeModal(ід);
    }
}

// ════════════════════════════════════════════════════
//   СТАНИ: ЗАВАНТАЖЕННЯ / ПОМИЛКА
// ════════════════════════════════════════════════════

function showLoadingState() {
    document.getElementById('exhibitsGrid').innerHTML = `
        <div class="loading">
            <div class="loading-spinner">⏳</div>
            <p>Завантажую дані...</p>
        </div>`;
}

function showErrorState() {
    document.getElementById('exhibitsGrid').innerHTML = `
        <div class="no-results">
            <div class="no-results-icon">❌</div>
            <h3>Помилка завантаження</h3>
            <p>Перевірте що сервер запущено на <strong>http://localhost:8080</strong></p>
        </div>`;
}

// ════════════════════════════════════════════════════
//   TOAST СПОВІЩЕННЯ
// ════════════════════════════════════════════════════

let тостТаймер = null;

/**
 * Показати сповіщення в куті екрану.
 * @param {string} повідомлення - текст
 * @param {'success'|'error'|'info'} тип - тип сповіщення
 */
function showToast(повідомлення, тип = 'info') {
    const тост = document.getElementById('toast');
    тост.textContent = повідомлення;

    // Скидаємо старі класи
    тост.className = 'toast';
    тост.classList.add(тип);

    // Показуємо
    setTimeout(() => тост.classList.add('show'), 10);

    // Ховаємо через 3 секунди
    if (тостТаймер) clearTimeout(тостТаймер);
    тостТаймер = setTimeout(() => {
        тост.classList.remove('show');
    }, 3000);
}

// ════════════════════════════════════════════════════
//   ДОПОМІЖНІ ФУНКЦІЇ
// ════════════════════════════════════════════════════

/** Очистити всі поля форми */
function clearForm() {
    ['formName','formYear','formCategory','formAuthor','formMaterial',
     'formDimensions','formOrigin','formPhotoUrl','formDescription'].forEach(ід => {
        document.getElementById(ід).value = '';
    });
    document.getElementById('formCondition').value = '';
}

/** Скоротити текст до maxLen символів */
function truncateText(текст, maxLen) {
    if (!текст) return '';
    return текст.length > maxLen ? текст.substring(0, maxLen) + '...' : текст;
}

/**
 * Захистити рядок від XSS (впровадження HTML).
 * Завжди використовуй це перед вставкою користувацьких даних у HTML!
 */
function escapeHtml(рядок) {
    if (рядок == null) return '';
    return String(рядок)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}

/** Екранувати рядок для вставки в атрибут onclick='...' */
function escapeJs(рядок) {
    if (рядок == null) return '';
    return String(рядок).replace(/'/g, "\\'").replace(/\n/g, ' ');
}

/** Встановити текст елемента за ID */
function setEl(ід, значення) {
    const el = document.getElementById(ід);
    if (el) el.textContent = значення;
}

/** Правильна відмінка числівника */
function відмінок(число, один, два, багато) {
    const n = Math.abs(число) % 100;
    const n1 = n % 10;
    if (n > 10 && n < 20) return багато;
    if (n1 > 1 && n1 < 5) return два;
    if (n1 === 1) return один;
    return багато;
}
