package ua.com.javarush.gnew;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Приклад Servlet Filter.
 * Демонструє:
 * 1. Реалізацію інтерфейсу Filter
 * 2. Методи init(), doFilter(), destroy()
 * 3. Ланцюжок фільтрів (filter chain)
 * 4. Логування запитів та відповідей
 * 5. Вимірювання часу обробки запиту
 *
 * Що таке Filter?
 * Filter - це компонент, який перехоплює запити до сервлетів або відповіді від них.
 * Фільтри використовуються для:
 * - Логування
 * - Автентифікації/Авторизації
 * - Стиснення даних
 * - Зміни кодування
 * - Валідації вхідних даних
 */
public class LoggingFilter implements Filter {

    private FilterConfig filterConfig;
    private boolean enabled = true;

    /**
     * Ініціалізація фільтра.
     * Викликається один раз при завантаженні фільтра.
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.filterConfig = filterConfig;

        // Читаємо параметр ініціалізації з web.xml
        String enabledParam = filterConfig.getInitParameter("enabled");
        if (enabledParam != null) {
            this.enabled = Boolean.parseBoolean(enabledParam);
        }

        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("LoggingFilter ініціалізовано: " + LocalDateTime.now());
        System.out.println("Статус: " + (enabled ? "УВІМКНЕНО" : "ВИМКНЕНО"));
        System.out.println("═══════════════════════════════════════════════════");
    }

    /**
     * Основний метод фільтрації.
     * Викликається для кожного запиту, який відповідає URL шаблону фільтра.
     *
     * @param request  запит
     * @param response відповідь
     * @param chain    ланцюжок фільтрів
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Перевіряємо, чи фільтр увімкнений
        if (!enabled) {
            // Якщо вимкнений - просто передаємо запит далі
            chain.doFilter(request, response);
            return;
        }

        // Приводимо до HTTP-специфічних типів
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Збираємо інформацію про запит
        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String queryString = httpRequest.getQueryString();
        String fullUrl = uri + (queryString != null ? "?" + queryString : "");
        String remoteAddr = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        // Час початку обробки
        long startTime = System.currentTimeMillis();

        // Форматер часу
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss.SSS");
        String timestamp = LocalDateTime.now().format(formatter);

        // Логування перед обробкою запиту
        System.out.println("\n┌─────────────────────────────────────────────────┐");
        System.out.println("│ 🔵 ВХІДНИЙ ЗАПИТ                                │");
        System.out.println("├─────────────────────────────────────────────────┤");
        System.out.println("│ Час:        " + padRight(timestamp, 36) + "│");
        System.out.println("│ Метод:      " + padRight(method, 36) + "│");
        System.out.println("│ URL:        " + padRight(fullUrl, 36) + "│");
        System.out.println("│ IP:         " + padRight(remoteAddr, 36) + "│");
        System.out.println("│ User-Agent: " + padRight(truncate(userAgent, 32), 36) + "│");
        System.out.println("└─────────────────────────────────────────────────┘");

        // Обробка запиту може призвести до виключення
        Exception exception = null;

        try {
            // *** ВАЖЛИВО ***
            // Передаємо запит далі по ланцюжку фільтрів до сервлета
            // Якщо не викликати chain.doFilter(), запит НЕ дійде до сервлета!
            chain.doFilter(request, response);

        } catch (Exception e) {
            exception = e;
            throw e; // Пробрасываем исключение дальше

        } finally {
            // Час завершення обробки
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            // Статус код відповіді
            int status = httpResponse.getStatus();

            // Визначаємо тип статусу
            String statusType;
            String statusIcon;
            if (status >= 200 && status < 300) {
                statusType = "SUCCESS";
                statusIcon = "✅";
            } else if (status >= 300 && status < 400) {
                statusType = "REDIRECT";
                statusIcon = "🔄";
            } else if (status >= 400 && status < 500) {
                statusType = "CLIENT ERROR";
                statusIcon = "⚠️";
            } else if (status >= 500) {
                statusType = "SERVER ERROR";
                statusIcon = "❌";
            } else {
                statusType = "INFO";
                statusIcon = "ℹ️";
            }

            // Логування після обробки запиту
            System.out.println("\n┌─────────────────────────────────────────────────┐");
            System.out.println("│ " + statusIcon + " ВІДПОВІДЬ " + padRight("", 38) + "│");
            System.out.println("├─────────────────────────────────────────────────┤");
            System.out.println("│ URL:        " + padRight(fullUrl, 36) + "│");
            System.out.println("│ Статус:     " + padRight(status + " (" + statusType + ")", 36) + "│");
            System.out.println("│ Час обробки:" + padRight(duration + " мс", 36) + "│");

            if (exception != null) {
                System.out.println("│ Помилка:    " + padRight(exception.getClass().getSimpleName(), 36) + "│");
            }

            System.out.println("└─────────────────────────────────────────────────┘");

            // Додаткове попередження для повільних запитів
            if (duration > 1000) {
                System.out.println("⚠️ УВАГА: Запит оброблявся більше 1 секунди!");
            }
        }
    }

    /**
     * Знищення фільтра.
     * Викликається один раз перед видаленням фільтра.
     */
    @Override
    public void destroy() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("LoggingFilter знищено: " + LocalDateTime.now());
        System.out.println("═══════════════════════════════════════════════════\n");
        this.filterConfig = null;
    }

    /**
     * Допоміжний метод для вирівнювання тексту праворуч
     */
    private String padRight(String text, int length) {
        if (text == null) {
            text = "null";
        }
        if (text.length() >= length) {
            return text.substring(0, length);
        }
        return text + " ".repeat(length - text.length());
    }

    /**
     * Допоміжний метод для обрізання тексту
     */
    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "null";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
