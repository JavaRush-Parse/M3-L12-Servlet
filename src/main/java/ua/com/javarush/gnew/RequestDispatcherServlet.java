package ua.com.javarush.gnew;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Приклад роботи з RequestDispatcher.
 * Демонструє:
 * 1. Forward - переадресація запиту на інший ресурс (servlet/JSP)
 * 2. Include - включення вмісту іншого ресурсу
 * 3. Передачу атрибутів між сервлетами
 * 4. Різницю між forward та sendRedirect
 *
 * Що таке RequestDispatcher?
 * Це об'єкт, який дозволяє сервлету переслати запит до іншого ресурсу
 * на сервері (servlet, JSP, HTML) або включити вміст іншого ресурсу
 * в поточну відповідь.
 */
public class RequestDispatcherServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");

        if ("forward".equals(action)) {
            // Демонстрація forward
            handleForward(request, response);

        } else if ("include".equals(action)) {
            // Демонстрація include
            handleInclude(request, response);

        } else {
            // Показуємо головну сторінку з поясненнями
            displayMainPage(request, response);
        }
    }

    /**
     * Демонстрація forward - переадресація на інший ресурс
     */
    private void handleForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Встановлюємо атрибути для передачі даних
        request.setAttribute("message", "Цей запит був переадресований (forwarded)!");
        request.setAttribute("originalServlet", "RequestDispatcherServlet");
        request.setAttribute("forwardTime", System.currentTimeMillis());

        // Отримуємо RequestDispatcher
        // Можна використати request.getRequestDispatcher() або
        // getServletContext().getRequestDispatcher()
        RequestDispatcher dispatcher = request.getRequestDispatcher("/dispatcher-target");

        // Forward - переадресовуємо запит
        // ВАЖЛИВО: після forward() не можна писати в response
        dispatcher.forward(request, response);
    }

    /**
     * Демонстрація include - включення вмісту іншого ресурсу
     */
    private void handleInclude(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        PrintWriter out = response.getWriter();

        try {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Приклад Include</title>");
            out.println(getStyles());
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🔄 RequestDispatcher - Include</h1>");

            out.println("<div class='info'>");
            out.println("<h2>📄 Основний контент (RequestDispatcherServlet):</h2>");
            out.println("<p>Це контент, згенерований основним сервлетом.</p>");
            out.println("<p>Час: " + System.currentTimeMillis() + "</p>");
            out.println("</div>");

            out.println("<div class='warning'>");
            out.println("<h2>➕ Включений контент (з іншого сервлета):</h2>");

            // Встановлюємо атрибут для включеного ресурсу
            request.setAttribute("includeMessage", "Дані передані через атрибут");

            // Include - включаємо вміст іншого ресурсу
            RequestDispatcher dispatcher = request.getRequestDispatcher("/dispatcher-target");
            dispatcher.include(request, response);

            out.println("</div>");

            out.println("<div class='success'>");
            out.println("<h2>✓ Контент після Include:</h2>");
            out.println("<p>Основний сервлет продовжує виконання після include().</p>");
            out.println("<p>Можна додавати більше контенту!</p>");
            out.println("</div>");

            out.println("<p><a href='" + request.getContextPath() + "/dispatcher'>← Назад до прикладів</a></p>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

        } finally {
            out.close();
        }
    }

    /**
     * Головна сторінка з поясненнями та прикладами
     */
    private void displayMainPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        PrintWriter out = response.getWriter();

        try {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>RequestDispatcher</title>");
            out.println(getStyles());
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🔄 RequestDispatcher</h1>");

            // Пояснення
            out.println("<div class='info'>");
            out.println("<h2>💡 Що таке RequestDispatcher?</h2>");
            out.println("<p><strong>RequestDispatcher</strong> - це інтерфейс, який надає можливість:</p>");
            out.println("<ul>");
            out.println("<li><strong>forward()</strong> - переслати запит на інший ресурс (servlet/JSP/HTML)</li>");
            out.println("<li><strong>include()</strong> - включити вміст іншого ресурсу в поточну відповідь</li>");
            out.println("</ul>");
            out.println("</div>");

            // Порівняння forward та include
            out.println("<h2>📊 Порівняння методів:</h2>");
            out.println("<table>");
            out.println("<tr><th>Характеристика</th><th>forward()</th><th>include()</th></tr>");
            out.println("<tr><td>Контроль</td><td>Повністю передається цільовому ресурсу</td><td>Залишається у поточного сервлета</td></tr>");
            out.println("<tr><td>Відповідь</td><td>Генерується цільовим ресурсом</td><td>Об'єднується з поточною відповіддю</td></tr>");
            out.println("<tr><td>URL в браузері</td><td>Не змінюється</td><td>Не змінюється</td></tr>");
            out.println("<tr><td>Виконання після виклику</td><td>Припиняється</td><td>Продовжується</td></tr>");
            out.println("<tr><td>Запис у response</td><td>Неможливий після forward</td><td>Можливий до і після</td></tr>");
            out.println("</table>");

            // Порівняння forward та sendRedirect
            out.println("<h2>🔀 Forward vs SendRedirect:</h2>");
            out.println("<table>");
            out.println("<tr><th>Характеристика</th><th>forward()</th><th>sendRedirect()</th></tr>");
            out.println("<tr><td>Запитів до сервера</td><td>1 запит</td><td>2 запити (клієнт робить новий запит)</td></tr>");
            out.println("<tr><td>URL в браузері</td><td>Старий URL</td><td>Новий URL</td></tr>");
            out.println("<tr><td>Передача атрибутів</td><td>Можлива</td><td>Неможлива (новий запит)</td></tr>");
            out.println("<tr><td>Швидкість</td><td>Швидше</td><td>Повільніше</td></tr>");
            out.println("<tr><td>Область видимості</td><td>В межах сервера</td><td>Може бути зовнішній URL</td></tr>");
            out.println("<tr><td>Метод HTTP</td><td>Зберігається</td><td>Завжди GET</td></tr>");
            out.println("</table>");

            // Інтерактивні приклади
            out.println("<h2>🧪 Інтерактивні Приклади:</h2>");

            out.println("<div class='example-section'>");
            out.println("<h3>1️⃣ Forward - Переадресація:</h3>");
            out.println("<p>Натисніть кнопку, щоб переслати запит на інший сервлет.</p>");
            out.println("<p>URL в браузері не зміниться, але контент буде згенеровано цільовим сервлетом.</p>");
            out.println("<a href='" + request.getRequestURI() + "?action=forward' class='button'>Спробувати Forward</a>");
            out.println("</div>");

            out.println("<div class='example-section'>");
            out.println("<h3>2️⃣ Include - Включення:</h3>");
            out.println("<p>Натисніть кнопку, щоб включити вміст іншого сервлета.</p>");
            out.println("<p>Основний сервлет продовжить виконання і додасть свій контент.</p>");
            out.println("<a href='" + request.getRequestURI() + "?action=include' class='button'>Спробувати Include</a>");
            out.println("</div>");

            // Коли використовувати
            out.println("<div class='warning'>");
            out.println("<h2>📋 Коли використовувати?</h2>");

            out.println("<h3>✓ Forward використовується для:</h3>");
            out.println("<ul>");
            out.println("<li>MVC паттерну (Servlet → JSP для відображення)</li>");
            out.println("<li>Делегування обробки іншому сервлету</li>");
            out.println("<li>Централізованої обробки помилок</li>");
            out.println("<li>Приховування внутрішньої структури застосунку</li>");
            out.println("</ul>");

            out.println("<h3>✓ Include використовується для:</h3>");
            out.println("<ul>");
            out.println("<li>Включення загальних компонентів (header, footer)</li>");
            out.println("<li>Повторного використання коду</li>");
            out.println("<li>Комбінування вмісту з різних джерел</li>");
            out.println("<li>Модульної структури сторінок</li>");
            out.println("</ul>");

            out.println("<h3>✓ SendRedirect використовується для:</h3>");
            out.println("<ul>");
            out.println("<li>Переходу на зовнішні URL</li>");
            out.println("<li>POST → Redirect → GET паттерну (запобігання повторній відправці форми)</li>");
            out.println("<li>Зміни URL в адресному рядку браузера</li>");
            out.println("<li>Переходу після успішної операції</li>");
            out.println("</ul>");
            out.println("</div>");

            // Приклад коду
            out.println("<div class='info'>");
            out.println("<h2>💻 Приклад коду:</h2>");
            out.println("<pre style='background-color: #f4f4f4; padding: 15px; border-radius: 4px; overflow-x: auto;'>");
            out.println("// Forward");
            out.println("request.setAttribute(\"data\", \"значення\");");
            out.println("RequestDispatcher dispatcher = request.getRequestDispatcher(\"/target\");");
            out.println("dispatcher.forward(request, response);");
            out.println();
            out.println("// Include");
            out.println("RequestDispatcher dispatcher = request.getRequestDispatcher(\"/header\");");
            out.println("dispatcher.include(request, response);");
            out.println("out.println(\"Основний контент\");");
            out.println();
            out.println("// SendRedirect");
            out.println("response.sendRedirect(\"success.jsp\");");
            out.println("</pre>");
            out.println("</div>");

            out.println("<h2>🔗 Навігація:</h2>");
            out.println("<p><a href='" + request.getContextPath() + "'>← На головну</a></p>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

        } finally {
            out.close();
        }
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
                    border-bottom: 3px solid #FF5722;
                    padding-bottom: 10px;
                }
                h2 {
                    color: #666;
                    margin-top: 30px;
                }
                h3 {
                    color: #555;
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
                .example-section {
                    background-color: #f8f9fa;
                    padding: 20px;
                    margin: 15px 0;
                    border-radius: 4px;
                    border: 1px solid #dee2e6;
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
                    background-color: #FF5722;
                    color: white;
                }
                tr:nth-child(even) {
                    background-color: #f2f2f2;
                }
                a {
                    color: #2196F3;
                    text-decoration: none;
                }
                a:hover {
                    text-decoration: underline;
                }
                .button {
                    display: inline-block;
                    background-color: #FF5722;
                    color: white;
                    padding: 12px 24px;
                    border-radius: 4px;
                    text-decoration: none;
                    font-weight: bold;
                }
                .button:hover {
                    background-color: #E64A19;
                    text-decoration: none;
                }
                pre {
                    font-family: 'Courier New', monospace;
                    font-size: 13px;
                    line-height: 1.5;
                }
                </style>
                """;
    }
}
