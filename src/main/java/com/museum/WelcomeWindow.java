package com.museum;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;

/**
 * Вікно-привітання що з'являється при запуску програми. (костиль)
 * Показує інструкцію з навігації та кнопку для відкриття сайту.
 * Swing — бібліотека Java для створення GUI (графічного інтерфейсу).
 */
public class WelcomeWindow extends JFrame {

    // Кольори у стилі музею
    private static final Color NAVY   = new Color(26,  60,  94);   // Темно-синій
    private static final Color GOLD   = new Color(200, 151, 58);   // Золотий
    private static final Color BG     = new Color(240, 244, 248);  // Світло-сірий фон
    private static final Color TEXT   = new Color(44,  62,  80);   // Основний текст
    private static final Color MUTED  = new Color(108, 122, 137);  // Другорядний текст
    private static final Color WARN   = new Color(146, 97,  18);   // Попередження

    public WelcomeWindow() {
        setTitle("Музейний каталог — Запуск");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Будуємо інтерфейс
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        root.add(buildHeader());
        root.add(buildGoldBar());
        root.add(buildBody());
        root.add(buildFooter());

        setContentPane(root);
        pack();

        // Розміщуємо вікно по центру екрану
        setLocationRelativeTo(null);
    }

    // ═══════════════════════════════════════════════
    //   ШАПКА (синя, з назвою музею)
    // ═══════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel panel = new JPanel();
        panel.setBackground(NAVY);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(24, 40, 20, 40));

        JLabel icon = new JLabel("🏛️");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 44));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Закарпатський краєзнавчий музей");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Електронний каталог-архів · версія 1.0");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(new Color(170, 195, 220));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(icon);
        panel.add(Box.createVerticalStrut(10));
        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);

        return panel;
    }

    // ═══════════════════════════════════════════════
    //   ЗОЛОТА СМУЖКА-РОЗДІЛЬНИК
    // ═══════════════════════════════════════════════
    private JPanel buildGoldBar() {
        JPanel bar = new JPanel();
        bar.setBackground(GOLD);
        bar.setPreferredSize(new Dimension(500, 3));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 3));
        return bar;
    }

    // ═══════════════════════════════════════════════
    //   ТІЛО (інструкція)
    // ═══════════════════════════════════════════════
    private JPanel buildBody() {
        JPanel panel = new JPanel();
        panel.setBackground(BG);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 36, 12, 36));

        // Заголовок інструкції
        addLabel(panel, "📖  ІНСТРУКЦІЯ З НАВІГАЦІЇ", NAVY, Font.BOLD, 13);
        panel.add(strut(14));

        // Адреса
        addLabel(panel, "🌐  Адреса сайту:  http://localhost:8080", TEXT, Font.BOLD, 13);
        panel.add(strut(10));

        // Акаунти
        addLabel(panel, "👤  Тестові акаунти:", TEXT, Font.BOLD, 12);
        addLabel(panel, "       admin  /  admin123    →  Адміністратор (повний доступ)", MUTED, Font.PLAIN, 12);
        addLabel(panel, "       viewer  /  viewer123  →  Переглядач (тільки читати)", MUTED, Font.PLAIN, 12);
        addLabel(panel, "       або  →  зареєструйся з власною email адресою", MUTED, Font.PLAIN, 12);
        panel.add(strut(10));

        // Можливості
        addLabel(panel, "🗂️  Можливості системи:", TEXT, Font.BOLD, 12);
        addLabel(panel, "       📂  Каталог — перегляд всіх 10 експонатів музею", TEXT, Font.PLAIN, 12);
        addLabel(panel, "       🔍  Пошук — за назвою, автором, роком, категорією", TEXT, Font.PLAIN, 12);
        addLabel(panel, "       ↕️  Сортування — за роком, назвою або категорією", TEXT, Font.PLAIN, 12);
        addLabel(panel, "       ➕  Додати / ✏️ Редагувати / 🗑️ Видалити (адмін)", TEXT, Font.PLAIN, 12);
        addLabel(panel, "       📊  Статистика — автоматично у верхній панелі", TEXT, Font.PLAIN, 12);
        addLabel(panel, "       🗄️  База даних → localhost:8080/h2-console", TEXT, Font.PLAIN, 12);
        panel.add(strut(12));

        // Попередження про час запуску
        addLabel(panel, "⏳  Зачекай кілька секунд — сервер ще запускається...", WARN, Font.ITALIC, 12);

        return panel;
    }

    // ═══════════════════════════════════════════════
    //   НИЖНЯ ЧАСТИНА (кнопка)
    // ═══════════════════════════════════════════════
    private JPanel buildFooter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 16));
        panel.setBackground(BG);

        JButton btn = new JButton("  ✅   Все зрозуміло! Відкрити сайт  ");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(NAVY);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(11, 28, 11, 28));

        // При натисканні — відкриваємо браузер і закриваємо вікно
        btn.addActionListener(e -> {
            openBrowser("http://localhost:8080");
            dispose(); // Закриваємо вікно (сервер продовжує працювати!)
        });

        // Підсвічування при наведенні
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(new Color(14, 48, 78));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(NAVY);
            }
        });

        panel.add(btn);
        return panel;
    }

    // ═══════════════════════════════════════════════
    //   ДОПОМІЖНІ МЕТОДИ
    // ═══════════════════════════════════════════════

    /** Додати рядок тексту до панелі */
    private void addLabel(JPanel panel, String text, Color color, int style, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(3));
    }

    /** Вертикальний відступ */
    private Component strut(int height) {
        return Box.createVerticalStrut(height);
    }

    /** Відкрити браузер за адресою */
    private void openBrowser(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            // Якщо браузер не відкрився — показуємо підказку
            JOptionPane.showMessageDialog(
                this,
                "Відкрий браузер вручну та перейди на:\n\n" + url,
                "Відкрий браузер",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
