package ua.com.javarush.gnew;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Приклад роботи з HTTP Cookies.
 * Демонструє:
 * 1. Створення та відправку cookies
 * 2. Читання cookies з запиту
 * 3. Налаштування властивостей cookie (час життя, шлях, домен)
 * 4. Видалення cookies
 * 5. Різницю між Cookie та Session
 *
 * Що таке Cookie?
 * Cookie - це невеликі фрагменти даних, які зберігаються на стороні клієнта (браузер).
 * Сервер відправляє cookies клієнту, і браузер автоматично відправляє їх назад
 * з кожним наступним запитом до того ж домену.
 */
public class CookieServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Читаємо існуючі cookies
            Cookie[] cookies = request.getCookies();

            // Лічильник відвідувань через cookie
            int visitCount = 0;
            String lastVisit = null;
            String userName = null;
            String theme = "light";

            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    switch (cookie.getName()) {
                        case "visitCount":
                            try {
                                visitCount = Integer.parseInt(cookie.getValue());
                            } catch (NumberFormatException e) {
                                visitCount = 0;
                            }
                            break;
                        case "lastVisit":
                            lastVisit = cookie.getValue();
                            break;
                        case "userName":
                            userName = cookie.getValue();
                            break;
                        case "theme":
                            theme = cookie.getValue();
                            break;
                    }
                }
            }

            // Збільшуємо лічильник і оновлюємо час
            visitCount++;
            String currentTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy_HH:mm:ss"));

            // Створюємо/оновлюємо cookies
            Cookie visitCookie = new Cookie("visitCount", String.valueOf(visitCount));
            visitCookie.setMaxAge(60 * 60 * 24 * 30); // 30 днів
            visitCookie.setPath(request.getContextPath() + "/");
            response.addCookie(visitCookie);

            Cookie timeCookie = new Cookie("lastVisit", currentTime);
            timeCookie.setMaxAge(60 * 60 * 24 * 30);
            timeCookie.setPath(request.getContextPath() + "/");
            response.addCookie(timeCookie);

            // Генеруємо HTML
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Робота з Cookies</title>");
            out.println(getStyles(theme));
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🍪 Робота з HTTP Cookies</h1>");

            // Статистика відвідувань
            out.println("<div class='success'>");
            out.println("<h2>👋 Вітаємо" + (userName != null ? ", " + userName : "") + "!</h2>");
            out.println("<p><strong>Ви відвідали цю сторінку: " + visitCount + " разів</strong></p>");
            if (lastVisit != null) {
                String formattedLastVisit = lastVisit.replace("_", " ");
                out.println("<p>Останній візит: " + formattedLastVisit + "</p>");
            }
            out.println("</div>");

            // Відображаємо всі cookies
            displayAllCookies(out, cookies);

            // Форми для роботи з cookies
            displayCookieForms(out, request, userName, theme);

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

        String action = request.getParameter("action");

        if ("setUserName".equals(action)) {
            // Встановлення імені користувача
            String userName = request.getParameter("userName");
            if (userName != null && !userName.trim().isEmpty()) {
                Cookie cookie = new Cookie("userName", userName);
                cookie.setMaxAge(60 * 60 * 24 * 365); // 1 рік
                cookie.setPath(request.getContextPath() + "/");
                response.addCookie(cookie);
            }

        } else if ("setTheme".equals(action)) {
            // Зміна теми
            String theme = request.getParameter("theme");
            if (theme != null && (theme.equals("light") || theme.equals("dark"))) {
                Cookie cookie = new Cookie("theme", theme);
                cookie.setMaxAge(60 * 60 * 24 * 365);
                cookie.setPath(request.getContextPath() + "/");
                response.addCookie(cookie);
            }

        } else if ("setCustomCookie".equals(action)) {
            // Створення користувацького cookie
            String name = request.getParameter("cookieName");
            String value = request.getParameter("cookieValue");
            String maxAgeStr = request.getParameter("maxAge");

            if (name != null && !name.trim().isEmpty() && value != null) {
                Cookie cookie = new Cookie(name, value);

                try {
                    int maxAge = Integer.parseInt(maxAgeStr);
                    cookie.setMaxAge(maxAge);
                } catch (NumberFormatException e) {
                    cookie.setMaxAge(60 * 60); // За замовчуванням 1 година
                }

                cookie.setPath(request.getContextPath() + "/");
                response.addCookie(cookie);
            }

        } else if ("deleteCookie".equals(action)) {
            // Видалення cookie
            String cookieName = request.getParameter("cookieName");
            if (cookieName != null && !cookieName.trim().isEmpty()) {
                Cookie cookie = new Cookie(cookieName, "");
                cookie.setMaxAge(0); // Видалення cookie
                cookie.setPath(request.getContextPath() + "/");
                response.addCookie(cookie);
            }

        } else if ("deleteAll".equals(action)) {
            // Видалення всіх cookies
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    Cookie deleteCookie = new Cookie(cookie.getName(), "");
                    deleteCookie.setMaxAge(0);
                    deleteCookie.setPath(request.getContextPath() + "/");
                    response.addCookie(deleteCookie);
                }
            }
        }

        // Перенаправлення назад
        response.sendRedirect(request.getRequestURI());
    }

    /**
     * Відображення всіх cookies
     */
    private void displayAllCookies(PrintWriter out, Cookie[] cookies) {
        out.println("<h2>📦 Всі Cookies:</h2>");

        if (cookies == null || cookies.length == 0) {
            out.println("<div class='warning'>");
            out.println("<p>⚠ Cookies відсутні. Створіть нові через форми нижче.</p>");
            out.println("</div>");
        } else {
            out.println("<table>");
            out.println("<tr><th>Назва</th><th>Значення</th><th>Max Age</th><th>Path</th><th>Secure</th><th>HttpOnly</th></tr>");

            for (Cookie cookie : cookies) {
                out.println("<tr>");
                out.println("<td><strong>" + cookie.getName() + "</strong></td>");
                out.println("<td>" + cookie.getValue() + "</td>");
                out.println("<td>" + (cookie.getMaxAge() == -1 ? "До закриття браузера" :
                        cookie.getMaxAge() + " сек") + "</td>");
                out.println("<td>" + (cookie.getPath() != null ? cookie.getPath() : "/") + "</td>");
                out.println("<td>" + (cookie.getSecure() ? "✓" : "✗") + "</td>");
                out.println("<td>" + (cookie.isHttpOnly() ? "✓" : "✗") + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");
        }
    }

    /**
     * Форми для роботи з cookies
     */
    private void displayCookieForms(PrintWriter out, HttpServletRequest request,
                                     String currentUserName, String currentTheme) {
        out.println("<h2>⚙️ Управління Cookies:</h2>");

        // Форма імені користувача
        out.println("<div class='form-section'>");
        out.println("<h3>1. Встановити ім'я користувача:</h3>");
        out.println("<form method='post' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='setUserName'>");
        out.println("<input type='text' name='userName' value='" +
                (currentUserName != null ? currentUserName : "") +
                "' placeholder='Ваше ім\\'я' style='flex: 1;'>");
        out.println("<button type='submit'>Зберегти</button>");
        out.println("</form>");
        out.println("</div>");

        // Форма вибору теми
        out.println("<div class='form-section'>");
        out.println("<h3>2. Вибрати тему:</h3>");
        out.println("<form method='post' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='setTheme'>");
        out.println("<select name='theme' style='flex: 1; padding: 10px;'>");
        out.println("<option value='light'" + ("light".equals(currentTheme) ? " selected" : "") + ">Світла тема</option>");
        out.println("<option value='dark'" + ("dark".equals(currentTheme) ? " selected" : "") + ">Темна тема</option>");
        out.println("</select>");
        out.println("<button type='submit'>Застосувати</button>");
        out.println("</form>");
        out.println("</div>");

        // Форма створення cookie
        out.println("<div class='form-section'>");
        out.println("<h3>3. Створити власний Cookie:</h3>");
        out.println("<form method='post'>");
        out.println("<input type='hidden' name='action' value='setCustomCookie'>");
        out.println("<div style='display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 10px; margin-bottom: 10px;'>");
        out.println("<input type='text' name='cookieName' placeholder='Назва' required>");
        out.println("<input type='text' name='cookieValue' placeholder='Значення' required>");
        out.println("<input type='number' name='maxAge' placeholder='Час життя (сек)' value='3600'>");
        out.println("</div>");
        out.println("<button type='submit'>Створити Cookie</button>");
        out.println("</form>");
        out.println("</div>");

        // Форма видалення cookie
        out.println("<div class='form-section'>");
        out.println("<h3>4. Видалити Cookie:</h3>");
        out.println("<form method='post' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='deleteCookie'>");
        out.println("<input type='text' name='cookieName' placeholder='Назва cookie' style='flex: 1;'>");
        out.println("<button type='submit' style='background-color: #dc3545;'>Видалити</button>");
        out.println("</form>");
        out.println("</div>");

        // Кнопка видалення всіх cookies
        out.println("<div class='form-section'>");
        out.println("<h3>5. Видалити всі Cookies:</h3>");
        out.println("<form method='post' onsubmit='return confirm(\"Видалити всі cookies?\");'>");
        out.println("<input type='hidden' name='action' value='deleteAll'>");
        out.println("<button type='submit' style='background-color: #dc3545;'>🗑️ Видалити Всі Cookies</button>");
        out.println("</form>");
        out.println("</div>");
    }

    /**
     * Пояснення про cookies
     */
    private void displayExplanation(PrintWriter out) {
        out.println("<div class='info'>");
        out.println("<h2>💡 Що таке Cookies?</h2>");

        out.println("<h3>Основні характеристики:</h3>");
        out.println("<ul>");
        out.println("<li><strong>Розмір:</strong> Максимум ~4KB на один cookie</li>");
        out.println("<li><strong>Зберігання:</strong> На стороні клієнта (браузер)</li>");
        out.println("<li><strong>Передача:</strong> Автоматично відправляється з кожним запитом</li>");
        out.println("<li><strong>Доступ:</strong> Доступний як серверу, так і JavaScript (якщо не HttpOnly)</li>");
        out.println("</ul>");

        out.println("<h3>Властивості Cookie:</h3>");
        out.println("<ul>");
        out.println("<li><strong>Name:</strong> Ім'я cookie (обов'язкове)</li>");
        out.println("<li><strong>Value:</strong> Значення cookie (обов'язкове)</li>");
        out.println("<li><strong>MaxAge:</strong> Час життя в секундах (-1 = до закриття браузера, 0 = видалити)</li>");
        out.println("<li><strong>Path:</strong> Шлях, для якого cookie доступний</li>");
        out.println("<li><strong>Domain:</strong> Домен, для якого cookie доступний</li>");
        out.println("<li><strong>Secure:</strong> Передавати тільки через HTTPS</li>");
        out.println("<li><strong>HttpOnly:</strong> Недоступний для JavaScript (захист від XSS)</li>");
        out.println("</ul>");

        out.println("<h3>Cookie vs Session:</h3>");
        out.println("<table>");
        out.println("<tr><th>Характеристика</th><th>Cookie</th><th>Session</th></tr>");
        out.println("<tr><td>Зберігання</td><td>На клієнті</td><td>На сервері</td></tr>");
        out.println("<tr><td>Розмір</td><td>~4KB</td><td>Необмежений</td></tr>");
        out.println("<tr><td>Безпека</td><td>Менш безпечно</td><td>Більш безпечно</td></tr>");
        out.println("<tr><td>Час життя</td><td>Налаштовується</td><td>До закриття браузера або таймауту</td></tr>");
        out.println("<tr><td>Продуктивність</td><td>Швидше</td><td>Повільніше (доступ до сервера)</td></tr>");
        out.println("</table>");

        out.println("<h3>📋 Типові випадки використання:</h3>");
        out.println("<ul>");
        out.println("<li>Запам'ятовування налаштувань користувача (тема, мова)</li>");
        out.println("<li>\"Запам'ятати мене\" при вході</li>");
        out.println("<li>Відстеження користувачів (аналітика)</li>");
        out.println("<li>Збереження ID сесії (JSESSIONID)</li>");
        out.println("<li>Персоналізація контенту</li>");
        out.println("</ul>");

        out.println("<h3>⚠️ Обмеження та безпека:</h3>");
        out.println("<ul>");
        out.println("<li>НЕ зберігайте чутливі дані (паролі, номери карток) в cookies</li>");
        out.println("<li>Використовуйте HttpOnly для захисту від XSS атак</li>");
        out.println("<li>Використовуйте Secure для HTTPS з'єднань</li>");
        out.println("<li>Браузери обмежують кількість cookies (~50 на домен)</li>");
        out.println("<li>Користувачі можуть вимкнути cookies в браузері</li>");
        out.println("</ul>");
        out.println("</div>");
    }

    /**
     * CSS стилі з підтримкою тем
     */
    private String getStyles(String theme) {
        boolean isDark = "dark".equals(theme);

        String bgColor = isDark ? "#1a1a1a" : "#f0f0f0";
        String containerBg = isDark ? "#2d2d2d" : "white";
        String textColor = isDark ? "#e0e0e0" : "#333";
        String headingColor = isDark ? "#b0b0b0" : "#666";
        String infoBg = isDark ? "#1e3a5f" : "#e7f3ff";
        String successBg = isDark ? "#1e4d2b" : "#d4edda";
        String warningBg = isDark ? "#5c4b1f" : "#fff3cd";
        String tableBorder = isDark ? "#444" : "#ddd";
        String evenRowBg = isDark ? "#383838" : "#f2f2f2";
        String formBg = isDark ? "#383838" : "#f8f9fa";
        String formBorder = isDark ? "#555" : "#dee2e6";
        String inputBg = isDark ? "#1a1a1a" : "white";

        return String.format("""
                <style>
                body {
                    font-family: Arial, sans-serif;
                    margin: 40px;
                    background-color: %s;
                    color: %s;
                }
                .container {
                    background-color: %s;
                    padding: 30px;
                    border-radius: 8px;
                    box-shadow: 0 2px 4px rgba(0,0,0,0.3);
                    max-width: 900px;
                    margin: 0 auto;
                }
                h1 {
                    color: %s;
                    border-bottom: 3px solid #e91e63;
                    padding-bottom: 10px;
                }
                h2 {
                    color: %s;
                    margin-top: 30px;
                }
                h3 {
                    color: %s;
                }
                .info {
                    background-color: %s;
                    padding: 15px;
                    border-left: 4px solid #2196F3;
                    margin: 15px 0;
                    border-radius: 4px;
                }
                .success {
                    background-color: %s;
                    padding: 15px;
                    border-left: 4px solid #28a745;
                    margin: 15px 0;
                    border-radius: 4px;
                }
                .warning {
                    background-color: %s;
                    padding: 15px;
                    border-left: 4px solid #FF9800;
                    margin: 15px 0;
                    border-radius: 4px;
                }
                table {
                    border-collapse: collapse;
                    width: 100%%;
                    margin: 20px 0;
                }
                th, td {
                    border: 1px solid %s;
                    padding: 12px;
                    text-align: left;
                }
                th {
                    background-color: #e91e63;
                    color: white;
                }
                tr:nth-child(even) {
                    background-color: %s;
                }
                .form-section {
                    background-color: %s;
                    padding: 15px;
                    margin: 15px 0;
                    border-radius: 4px;
                    border: 1px solid %s;
                }
                input[type='text'],
                input[type='number'],
                select {
                    padding: 10px;
                    border: 1px solid %s;
                    border-radius: 4px;
                    font-size: 14px;
                    background-color: %s;
                    color: %s;
                }
                button {
                    background-color: #e91e63;
                    color: white;
                    padding: 10px 20px;
                    border: none;
                    border-radius: 4px;
                    cursor: pointer;
                    font-size: 14px;
                }
                button:hover {
                    background-color: #c2185b;
                }
                a {
                    color: #2196F3;
                    text-decoration: none;
                }
                a:hover {
                    text-decoration: underline;
                }
                </style>
                """, bgColor, textColor, containerBg, textColor, headingColor, headingColor, infoBg, successBg, warningBg, tableBorder, evenRowBg, formBg, formBorder, formBorder, inputBg, textColor);
    }
}
