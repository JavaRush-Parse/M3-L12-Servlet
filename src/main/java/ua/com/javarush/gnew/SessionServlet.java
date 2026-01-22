package ua.com.javarush.gnew;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;

/**
 * Приклад роботи з HttpSession.
 * Демонструє:
 * 1. Створення та отримання сесії
 * 2. Збереження та отримання атрибутів сесії
 * 3. Видалення атрибутів
 * 4. Інвалідацію (знищення) сесії
 * 5. Налаштування часу життя сесії
 * 6. Отримання інформації про сесію
 *
 * Що таке HttpSession?
 * Сесія - це механізм для збереження даних користувача між запитами.
 * Кожному користувачу призначається унікальний ідентифікатор сесії (JSESSIONID),
 * який зберігається в cookie або передається через URL.
 */
public class SessionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Отримуємо або створюємо сесію
            // true - створити нову, якщо не існує
            // false - повернути null, якщо не існує
            HttpSession session = request.getSession(true);

            // Перевіряємо, чи це нова сесія
            boolean isNewSession = session.isNew();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Управління Сесією</title>");
            out.println(getStyles());
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🔐 Управління HTTP Сесією</h1>");

            // Відображаємо статус сесії
            if (isNewSession) {
                out.println("<div class='success'>");
                out.println("<h2>✓ Нова сесія створена!</h2>");
                out.println("<p>Ви відвідали цю сторінку вперше або попередня сесія закінчилась.</p>");
                out.println("</div>");

                // Ініціалізуємо лічильник відвідувань
                session.setAttribute("visitCount", 1);
                session.setAttribute("userName", "Гість");
            } else {
                out.println("<div class='info'>");
                out.println("<h2>🔄 Існуюча сесія</h2>");
                out.println("<p>Ви повернулись! Ваші дані збережені в сесії.</p>");
                out.println("</div>");

                // Збільшуємо лічильник відвідувань
                Integer visitCount = (Integer) session.getAttribute("visitCount");
                if (visitCount == null) {
                    visitCount = 1;
                } else {
                    visitCount++;
                }
                session.setAttribute("visitCount", visitCount);
            }

            // Відображаємо інформацію про сесію
            displaySessionInfo(out, session);

            // Відображаємо атрибути сесії
            displaySessionAttributes(out, session);

            // Форма для роботи з атрибутами
            displaySessionManagementForm(out, request);

            // Пояснення
            displayExplanation(out);

            out.println("<h2>🔗 Навігація:</h2>");
            out.println("<p><a href='" + request.getContextPath() + "'>← На головну</a></p>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

        } finally {
            out.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();

        // Обробка різних дій з сесією
        String action = request.getParameter("action");

        if ("setAttribute".equals(action)) {
            // Додавання атрибуту
            String key = request.getParameter("key");
            String value = request.getParameter("value");

            if (key != null && !key.trim().isEmpty() && value != null) {
                session.setAttribute(key, value);
            }

        } else if ("removeAttribute".equals(action)) {
            // Видалення атрибуту
            String key = request.getParameter("key");
            if (key != null && !key.trim().isEmpty()) {
                session.removeAttribute(key);
            }

        } else if ("invalidate".equals(action)) {
            // Знищення сесії
            session.invalidate();
            response.sendRedirect(request.getRequestURI() + "?message=invalidated");
            return;

        } else if ("setMaxInterval".equals(action)) {
            // Встановлення максимального часу неактивності
            String intervalStr = request.getParameter("interval");
            try {
                int interval = Integer.parseInt(intervalStr);
                session.setMaxInactiveInterval(interval);
            } catch (NumberFormatException e) {
                // Ігноруємо помилку
            }

        } else if ("setUserName".equals(action)) {
            // Встановлення імені користувача
            String userName = request.getParameter("userName");
            if (userName != null && !userName.trim().isEmpty()) {
                session.setAttribute("userName", userName);
            }
        }

        // Перенаправляємо назад на GET
        response.sendRedirect(request.getRequestURI());
    }

    /**
     * Відображення інформації про сесію
     */
    private void displaySessionInfo(PrintWriter out, HttpSession session) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        // Час створення сесії
        LocalDateTime creationTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(session.getCreationTime()),
                ZoneId.systemDefault()
        );

        // Час останнього доступу
        LocalDateTime lastAccessTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(session.getLastAccessedTime()),
                ZoneId.systemDefault()
        );

        out.println("<h2>📊 Інформація про Сесію:</h2>");
        out.println("<table>");
        out.println("<tr><th>Параметр</th><th>Значення</th></tr>");
        out.println("<tr><td><strong>ID Сесії</strong></td><td><code>" + session.getId() + "</code></td></tr>");
        out.println("<tr><td><strong>Час створення</strong></td><td>" + creationTime.format(formatter) + "</td></tr>");
        out.println("<tr><td><strong>Останній доступ</strong></td><td>" + lastAccessTime.format(formatter) + "</td></tr>");
        out.println("<tr><td><strong>Максимальний час неактивності</strong></td><td>" +
                session.getMaxInactiveInterval() + " секунд (" +
                (session.getMaxInactiveInterval() / 60) + " хвилин)</td></tr>");
        out.println("<tr><td><strong>Нова сесія?</strong></td><td>" +
                (session.isNew() ? "Так ✓" : "Ні") + "</td></tr>");
        out.println("</table>");
    }

    /**
     * Відображення атрибутів сесії
     */
    private void displaySessionAttributes(PrintWriter out, HttpSession session) {
        out.println("<h2>📦 Атрибути Сесії:</h2>");

        Enumeration<String> attributeNames = session.getAttributeNames();

        if (!attributeNames.hasMoreElements()) {
            out.println("<div class='warning'>");
            out.println("<p>⚠ Атрибути відсутні. Додайте нові атрибути через форму нижче.</p>");
            out.println("</div>");
        } else {
            out.println("<table>");
            out.println("<tr><th>Назва</th><th>Значення</th><th>Тип</th></tr>");

            while (attributeNames.hasMoreElements()) {
                String name = attributeNames.nextElement();
                Object value = session.getAttribute(name);

                out.println("<tr>");
                out.println("<td><strong>" + name + "</strong></td>");
                out.println("<td>" + value + "</td>");
                out.println("<td><em>" + value.getClass().getSimpleName() + "</em></td>");
                out.println("</tr>");
            }

            out.println("</table>");
        }

        // Спеціальне відображення для лічильника відвідувань
        Integer visitCount = (Integer) session.getAttribute("visitCount");
        if (visitCount != null) {
            out.println("<div class='success'>");
            out.println("<h3>👤 Ви відвідали цю сторінку: <strong>" + visitCount + "</strong> разів</h3>");
            out.println("</div>");
        }
    }

    /**
     * Форма для управління сесією
     */
    private void displaySessionManagementForm(PrintWriter out, HttpServletRequest request) {
        HttpSession session = request.getSession();
        String currentUserName = (String) session.getAttribute("userName");

        out.println("<h2>⚙️ Управління Сесією:</h2>");

        // Форма зміни імені
        out.println("<div class='form-section'>");
        out.println("<h3>1. Змінити ім'я користувача:</h3>");
        out.println("<form method='post' action='" + request.getRequestURI() + "' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='setUserName'>");
        out.println("<input type='text' name='userName' value='" + (currentUserName != null ? currentUserName : "") +
                "' placeholder='Введіть ваше ім\\'я' style='flex: 1;'>");
        out.println("<button type='submit'>Зберегти ім'я</button>");
        out.println("</form>");
        out.println("</div>");

        // Форма додавання атрибуту
        out.println("<div class='form-section'>");
        out.println("<h3>2. Додати атрибут до сесії:</h3>");
        out.println("<form method='post' action='" + request.getRequestURI() + "' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='setAttribute'>");
        out.println("<input type='text' name='key' placeholder='Назва атрибуту' style='flex: 1;'>");
        out.println("<input type='text' name='value' placeholder='Значення' style='flex: 1;'>");
        out.println("<button type='submit'>Додати</button>");
        out.println("</form>");
        out.println("</div>");

        // Форма видалення атрибуту
        out.println("<div class='form-section'>");
        out.println("<h3>3. Видалити атрибут:</h3>");
        out.println("<form method='post' action='" + request.getRequestURI() + "' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='removeAttribute'>");
        out.println("<input type='text' name='key' placeholder='Назва атрибуту' style='flex: 1;'>");
        out.println("<button type='submit' style='background-color: #dc3545;'>Видалити</button>");
        out.println("</form>");
        out.println("</div>");

        // Форма зміни часу життя
        out.println("<div class='form-section'>");
        out.println("<h3>4. Змінити час неактивності (секунди):</h3>");
        out.println("<form method='post' action='" + request.getRequestURI() + "' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='setMaxInterval'>");
        out.println("<input type='number' name='interval' value='" + session.getMaxInactiveInterval() +
                "' min='60' style='flex: 1;'>");
        out.println("<button type='submit'>Змінити</button>");
        out.println("</form>");
        out.println("</div>");

        // Кнопка знищення сесії
        out.println("<div class='form-section'>");
        out.println("<h3>5. Знищити сесію:</h3>");
        out.println("<form method='post' action='" + request.getRequestURI() + "' " +
                "onsubmit='return confirm(\"Ви впевнені? Всі дані сесії будуть видалені.\");'>");
        out.println("<input type='hidden' name='action' value='invalidate'>");
        out.println("<button type='submit' style='background-color: #dc3545;'>🗑️ Знищити Сесію</button>");
        out.println("</form>");
        out.println("</div>");

        // Перевірка повідомлення про знищення
        String message = request.getParameter("message");
        if ("invalidated".equals(message)) {
            out.println("<div class='warning'>");
            out.println("<p><strong>✓ Стара сесія знищена. Створено нову сесію.</strong></p>");
            out.println("</div>");
        }
    }

    /**
     * Пояснення роботи сесій
     */
    private void displayExplanation(PrintWriter out) {
        out.println("<div class='info'>");
        out.println("<h2>💡 Як працюють сесії?</h2>");
        out.println("<ul>");
        out.println("<li><strong>Створення:</strong> Сесія створюється при першому виклику request.getSession()</li>");
        out.println("<li><strong>Ідентифікація:</strong> Кожній сесії присвоюється унікальний ID (JSESSIONID)</li>");
        out.println("<li><strong>Збереження ID:</strong> ID зберігається в cookie або передається через URL</li>");
        out.println("<li><strong>Атрибути:</strong> Можна зберігати будь-які Java об'єкти через setAttribute()</li>");
        out.println("<li><strong>Час життя:</strong> Сесія автоматично знищується після періоду неактивності</li>");
        out.println("<li><strong>Знищення:</strong> Можна вручну знищити через invalidate()</li>");
        out.println("</ul>");

        out.println("<h3>📋 Типові випадки використання:</h3>");
        out.println("<ul>");
        out.println("<li>Аутентифікація користувачів (збереження даних про вхід)</li>");
        out.println("<li>Кошик покупок в інтернет-магазинах</li>");
        out.println("<li>Багатокрокові форми (wizard)</li>");
        out.println("<li>Персоналізація налаштувань користувача</li>");
        out.println("<li>Тимчасове збереження даних між запитами</li>");
        out.println("</ul>");

        out.println("<h3>⚠️ Важливо пам'ятати:</h3>");
        out.println("<ul>");
        out.println("<li>Сесія зберігається на сервері, займає пам'ять</li>");
        out.println("<li>Не зберігайте великі об'єкти в сесії</li>");
        out.println("<li>Сесія не підходить для чутливих даних без шифрування</li>");
        out.println("<li>При горизонтальному масштабуванні потрібна синхронізація сесій</li>");
        out.println("</ul>");
        out.println("</div>");
    }

    /**
     * CSS стилі
     */
    private String getStyles() {
        return """
                <style>
                body {
                    font-family: Arial, sans-serif;
                    margin: 40px;
                    background-color: #f0f0f0;
                }
                .container {
                    background-color: white;
                    padding: 30px;
                    border-radius: 8px;
                    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
                    max-width: 900px;
                    margin: 0 auto;
                }
                h1 {
                    color: #333;
                    border-bottom: 3px solid #6f42c1;
                    padding-bottom: 10px;
                }
                h2 {
                    color: #666;
                    margin-top: 30px;
                }
                h3 {
                    color: #555;
                    margin-top: 15px;
                }
                .info {
                    background-color: #e7f3ff;
                    padding: 15px;
                    border-left: 4px solid #2196F3;
                    margin: 15px 0;
                    border-radius: 4px;
                }
                .success {
                    background-color: #d4edda;
                    padding: 15px;
                    border-left: 4px solid #28a745;
                    margin: 15px 0;
                    border-radius: 4px;
                }
                .warning {
                    background-color: #fff3cd;
                    padding: 15px;
                    border-left: 4px solid #FF9800;
                    margin: 15px 0;
                    border-radius: 4px;
                }
                table {
                    border-collapse: collapse;
                    width: 100%;
                    margin: 20px 0;
                }
                th, td {
                    border: 1px solid #ddd;
                    padding: 12px;
                    text-align: left;
                }
                th {
                    background-color: #6f42c1;
                    color: white;
                }
                tr:nth-child(even) {
                    background-color: #f2f2f2;
                }
                .form-section {
                    background-color: #f8f9fa;
                    padding: 15px;
                    margin: 15px 0;
                    border-radius: 4px;
                    border: 1px solid #dee2e6;
                }
                input[type='text'],
                input[type='number'] {
                    padding: 10px;
                    border: 1px solid #ddd;
                    border-radius: 4px;
                    font-size: 14px;
                }
                button {
                    background-color: #6f42c1;
                    color: white;
                    padding: 10px 20px;
                    border: none;
                    border-radius: 4px;
                    cursor: pointer;
                    font-size: 14px;
                }
                button:hover {
                    background-color: #5a32a3;
                }
                a {
                    color: #2196F3;
                    text-decoration: none;
                }
                a:hover {
                    text-decoration: underline;
                }
                code {
                    background-color: #f4f4f4;
                    padding: 2px 6px;
                    border-radius: 3px;
                    font-family: 'Courier New', monospace;
                    font-size: 13px;
                }
                </style>
                """;
    }
}
