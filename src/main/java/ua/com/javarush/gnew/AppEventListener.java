package ua.com.javarush.gnew;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Приклад Event Listeners.
 * Демонструє:
 * 1. ServletContextListener - події життєвого циклу застосунку
 * 2. HttpSessionListener - події життєвого циклу сесії
 * 3. Відстеження активних сесій
 * 4. Ініціалізація та очищення ресурсів
 *
 * Що таке Event Listener?
 * Listener - це компонент, який "слухає" події в веб-застосунку і реагує на них.
 * Види listeners:
 * - ServletContextListener - події застосунку (запуск/зупинка)
 * - HttpSessionListener - події сесії (створення/знищення)
 * - ServletRequestListener - події запиту
 * - ServletContextAttributeListener - зміни атрибутів застосунку
 * - HttpSessionAttributeListener - зміни атрибутів сесії
 * - ServletRequestAttributeListener - зміни атрибутів запиту
 */
public class AppEventListener implements ServletContextListener, HttpSessionListener {

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    // ═══════════════════════════════════════════════════════════════════
    // ServletContextListener - події життєвого циклу застосунку
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Подія: застосунок ініціалізується (запускається).
     * Це перший метод, який викликається при старті застосунку,
     * ДО ініціалізації будь-яких сервлетів або фільтрів.
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        System.out.println("\n");
        System.out.println("╔═════════════════════════════════════════════════════════════╗");
        System.out.println("║         🚀 ЗАСТОСУНОК ЗАПУСКАЄТЬСЯ                         ║");
        System.out.println("╠═════════════════════════════════════════════════════════════╣");
        System.out.println("║ Час:    " + padRight(LocalDateTime.now().format(formatter), 50) + "║");
        System.out.println("║ Назва:  " + padRight(context.getServletContextName(), 50) + "║");
        System.out.println("║ Шлях:   " + padRight(context.getContextPath(), 50) + "║");
        System.out.println("╚═════════════════════════════════════════════════════════════╝");

        // Ініціалізація глобальних ресурсів
        initializeApplicationResources(context);

        System.out.println("✅ Застосунок успішно ініціалізовано\n");
    }

    /**
     * Подія: застосунок знищується (зупиняється).
     * Це останній метод, який викликається перед зупинкою застосунку,
     * ПІСЛЯ знищення всіх сервлетів та фільтрів.
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        System.out.println("\n");
        System.out.println("╔═════════════════════════════════════════════════════════════╗");
        System.out.println("║         🛑 ЗАСТОСУНОК ЗУПИНЯЄТЬСЯ                          ║");
        System.out.println("╠═════════════════════════════════════════════════════════════╣");
        System.out.println("║ Час:    " + padRight(LocalDateTime.now().format(formatter), 50) + "║");

        // Отримуємо статистику
        Integer activeSessions = (Integer) context.getAttribute("activeSessions");
        Integer totalSessions = (Integer) context.getAttribute("totalSessions");
        Long startTime = (Long) context.getAttribute("appStartTime");

        if (activeSessions != null) {
            System.out.println("║ Активних сесій: " + padRight(String.valueOf(activeSessions), 44) + "║");
        }
        if (totalSessions != null) {
            System.out.println("║ Всього сесій:   " + padRight(String.valueOf(totalSessions), 44) + "║");
        }
        if (startTime != null) {
            long uptime = (System.currentTimeMillis() - startTime) / 1000;
            String uptimeStr = String.format("%d год %d хв %d сек",
                    uptime / 3600, (uptime % 3600) / 60, uptime % 60);
            System.out.println("║ Час роботи:     " + padRight(uptimeStr, 44) + "║");
        }

        System.out.println("╚═════════════════════════════════════════════════════════════╝");

        // Очищення ресурсів
        cleanupApplicationResources(context);

        System.out.println("✅ Застосунок успішно зупинено\n");
    }

    // ═══════════════════════════════════════════════════════════════════
    // HttpSessionListener - події життєвого циклу сесії
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Подія: нова сесія створена.
     * Викликається при першому виклику request.getSession() для нового користувача.
     */
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();

        // Атомарно збільшуємо лічильники
        synchronized (this) {
            Integer activeSessions = (Integer) context.getAttribute("activeSessions");
            Integer totalSessions = (Integer) context.getAttribute("totalSessions");

            activeSessions = (activeSessions == null) ? 1 : activeSessions + 1;
            totalSessions = (totalSessions == null) ? 1 : totalSessions + 1;

            context.setAttribute("activeSessions", activeSessions);
            context.setAttribute("totalSessions", totalSessions);

            System.out.println("\n┌─────────────────────────────────────────────────────┐");
            System.out.println("│ 🟢 НОВА СЕСІЯ СТВОРЕНА                              │");
            System.out.println("├─────────────────────────────────────────────────────┤");
            System.out.println("│ ID сесії:        " + padRight(se.getSession().getId().substring(0, 20) + "...", 32) + "│");
            System.out.println("│ Час створення:   " + padRight(LocalDateTime.now().format(formatter), 32) + "│");
            System.out.println("│ Max неактивність:" + padRight(se.getSession().getMaxInactiveInterval() + " сек", 32) + "│");
            System.out.println("│ Активних сесій:  " + padRight(String.valueOf(activeSessions), 32) + "│");
            System.out.println("│ Всього сесій:    " + padRight(String.valueOf(totalSessions), 32) + "│");
            System.out.println("└─────────────────────────────────────────────────────┘\n");
        }
    }

    /**
     * Подія: сесія знищена.
     * Викликається при виклику session.invalidate() або після таймауту сесії.
     */
    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();

        // Атомарно зменшуємо лічильник активних сесій
        synchronized (this) {
            Integer activeSessions = (Integer) context.getAttribute("activeSessions");
            if (activeSessions != null && activeSessions > 0) {
                activeSessions--;
                context.setAttribute("activeSessions", activeSessions);
            }

            System.out.println("\n┌─────────────────────────────────────────────────────┐");
            System.out.println("│ 🔴 СЕСІЯ ЗНИЩЕНА                                    │");
            System.out.println("├─────────────────────────────────────────────────────┤");
            System.out.println("│ ID сесії:        " + padRight(se.getSession().getId().substring(0, 20) + "...", 32) + "│");
            System.out.println("│ Час знищення:    " + padRight(LocalDateTime.now().format(formatter), 32) + "│");
            System.out.println("│ Активних сесій:  " + padRight(String.valueOf(activeSessions), 32) + "│");
            System.out.println("└─────────────────────────────────────────────────────┘\n");
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // Допоміжні методи
    // ═══════════════════════════════════════════════════════════════════

    /**
     * Ініціалізація ресурсів застосунку
     */
    private void initializeApplicationResources(ServletContext context) {
        System.out.println("\n📦 Ініціалізація ресурсів застосунку...");

        // Ініціалізуємо лічильники
        context.setAttribute("activeSessions", 0);
        context.setAttribute("totalSessions", 0);
        context.setAttribute("appVisitCount", 0);
        context.setAttribute("appStartTime", System.currentTimeMillis());

        System.out.println("   ✓ Лічильники ініціалізовано");

        // Тут можна додати:
        // - Ініціалізацію підключення до БД
        // - Завантаження конфігурації
        // - Запуск фонових потоків
        // - Ініціалізацію кешу
        // - Завантаження ресурсів
        System.out.println("   ✓ Можна додати ініціалізацію БД, кешу, конфігурації");

        System.out.println("   ✓ Всі ресурси готові до роботи\n");
    }

    /**
     * Очищення ресурсів застосунку
     */
    private void cleanupApplicationResources(ServletContext context) {
        System.out.println("\n🧹 Очищення ресурсів застосунку...");

        // Тут можна додати:
        // - Закриття підключень до БД
        // - Зупинка фонових потоків
        // - Очищення кешу
        // - Збереження статистики
        // - Закриття файлів

        System.out.println("   ✓ Можна додати закриття БД, зупинку потоків, очищення кешу");
        System.out.println("   ✓ Всі ресурси звільнено\n");
    }

    /**
     * Допоміжний метод для вирівнювання тексту
     */
    private String padRight(String text, int length) {
        if (text == null) {
            text = "null";
        }
        // Обмежуємо довжину, якщо текст занадто довгий
        if (text.length() > length) {
            return text.substring(0, length);
        }
        // Додаємо пробіли праворуч
        return text + " ".repeat(length - text.length());
    }
}
