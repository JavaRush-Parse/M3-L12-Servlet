package ua.com.javarush.gnew;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;

/**
 * Приклад роботи з ServletContext.
 * Демонструє:
 * 1. Отримання ServletContext
 * 2. Робота з атрибутами на рівні застосунку
 * 3. Отримання параметрів ініціалізації з web.xml
 * 4. Отримання інформації про сервер
 * 5. Різниця між ServletContext, HttpSession та ServletRequest
 *
 * Що таке ServletContext?
 * ServletContext - це об'єкт, який представляє весь веб-застосунок.
 * Існує один екземпляр ServletContext на весь застосунок.
 * Використовується для зберігання даних, доступних всім сервлетам.
 */
public class ServletContextServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        super.init();

        // При ініціалізації можна встановити загальні для застосунку дані
        ServletContext context = getServletContext();

        // Перевіряємо, чи вже ініціалізовано лічильник відвідувань
        if (context.getAttribute("appVisitCount") == null) {
            context.setAttribute("appVisitCount", 0);
            context.setAttribute("appStartTime", System.currentTimeMillis());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        // Отримуємо ServletContext
        ServletContext context = getServletContext();

        // Збільшуємо лічильник відвідувань застосунку
        synchronized (this) {
            Integer visitCount = (Integer) context.getAttribute("appVisitCount");
            if (visitCount == null) {
                visitCount = 0;
            }
            context.setAttribute("appVisitCount", visitCount + 1);
        }

        PrintWriter out = response.getWriter();

        try {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>ServletContext</title>");
            out.println(getStyles());
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🌐 ServletContext - Контекст Застосунку</h1>");

            // Інформація про сервер
            displayServerInfo(out, context);

            // Інформація про застосунок
            displayApplicationInfo(out, context);

            // Атрибути контексту
            displayContextAttributes(out, context);

            // Параметри ініціалізації
            displayInitParameters(out, context);

            // Форма для роботи з атрибутами
            displayManagementForm(out, request);

            // Порівняння областей видимості
            displayScopeComparison(out);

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
        ServletContext context = getServletContext();

        String action = request.getParameter("action");

        if ("setAttribute".equals(action)) {
            // Додавання атрибуту
            String key = request.getParameter("key");
            String value = request.getParameter("value");

            if (key != null && !key.trim().isEmpty() && value != null) {
                context.setAttribute(key, value);
            }

        } else if ("removeAttribute".equals(action)) {
            // Видалення атрибуту
            String key = request.getParameter("key");
            if (key != null && !key.trim().isEmpty()) {
                context.removeAttribute(key);
            }

        } else if ("resetCounter".equals(action)) {
            // Скидання лічильника
            context.setAttribute("appVisitCount", 0);
        }

        response.sendRedirect(request.getRequestURI());
    }

    /**
     * Інформація про сервер
     */
    private void displayServerInfo(PrintWriter out, ServletContext context) {
        out.println("<h2>🖥️ Інформація про Сервер:</h2>");
        out.println("<table>");
        out.println("<tr><th>Параметр</th><th>Значення</th></tr>");
        out.println("<tr><td><strong>Servlet Container</strong></td><td>" + context.getServerInfo() + "</td></tr>");
        out.println("<tr><td><strong>Major Version</strong></td><td>" + context.getMajorVersion() + "</td></tr>");
        out.println("<tr><td><strong>Minor Version</strong></td><td>" + context.getMinorVersion() + "</td></tr>");
        out.println("<tr><td><strong>Effective Major Version</strong></td><td>" +
                context.getEffectiveMajorVersion() + "</td></tr>");
        out.println("<tr><td><strong>Effective Minor Version</strong></td><td>" +
                context.getEffectiveMinorVersion() + "</td></tr>");
        out.println("</table>");
    }

    /**
     * Інформація про застосунок
     */
    private void displayApplicationInfo(PrintWriter out, ServletContext context) {
        Long startTime = (Long) context.getAttribute("appStartTime");
        Integer visitCount = (Integer) context.getAttribute("appVisitCount");

        out.println("<h2>📱 Інформація про Застосунок:</h2>");
        out.println("<table>");
        out.println("<tr><th>Параметр</th><th>Значення</th></tr>");
        out.println("<tr><td><strong>Context Path</strong></td><td>" + context.getContextPath() + "</td></tr>");
        out.println("<tr><td><strong>Servlet Context Name</strong></td><td>" + context.getServletContextName() + "</td></tr>");
        out.println("<tr><td><strong>Real Path \"/\"</strong></td><td>" + context.getRealPath("/") + "</td></tr>");

        if (startTime != null) {
            long uptime = (System.currentTimeMillis() - startTime) / 1000;
            long hours = uptime / 3600;
            long minutes = (uptime % 3600) / 60;
            long seconds = uptime % 60;

            out.println("<tr><td><strong>Час роботи</strong></td><td>" +
                    String.format("%d год %d хв %d сек", hours, minutes, seconds) + "</td></tr>");
        }

        if (visitCount != null) {
            out.println("<tr><td><strong>Всього відвідувань</strong></td><td><strong>" +
                    visitCount + "</strong></td></tr>");
        }

        out.println("</table>");
    }

    /**
     * Атрибути контексту
     */
    private void displayContextAttributes(PrintWriter out, ServletContext context) {
        out.println("<h2>📦 Атрибути ServletContext:</h2>");

        Enumeration<String> attributeNames = context.getAttributeNames();
        boolean hasAttributes = false;

        out.println("<table>");
        out.println("<tr><th>Назва</th><th>Значення</th><th>Тип</th></tr>");

        while (attributeNames.hasMoreElements()) {
            hasAttributes = true;
            String name = attributeNames.nextElement();
            Object value = context.getAttribute(name);

            // Пропускаємо внутрішні атрибути сервера
            if (name.startsWith("org.apache") || name.startsWith("javax.servlet")) {
                continue;
            }

            out.println("<tr>");
            out.println("<td><strong>" + name + "</strong></td>");
            out.println("<td>" + value + "</td>");
            out.println("<td><em>" + value.getClass().getSimpleName() + "</em></td>");
            out.println("</tr>");
        }

        out.println("</table>");

        if (!hasAttributes) {
            out.println("<div class='warning'>");
            out.println("<p>⚠ Власні атрибути відсутні. Додайте через форму нижче.</p>");
            out.println("</div>");
        }
    }

    /**
     * Параметри ініціалізації з web.xml
     */
    private void displayInitParameters(PrintWriter out, ServletContext context) {
        out.println("<h2>⚙️ Параметри Ініціалізації (з web.xml):</h2>");

        Enumeration<String> paramNames = context.getInitParameterNames();

        if (!paramNames.hasMoreElements()) {
            out.println("<div class='warning'>");
            out.println("<p>⚠ Параметри ініціалізації відсутні.</p>");
            out.println("<p>Додайте &lt;context-param&gt; в web.xml для створення глобальних параметрів застосунку.</p>");
            out.println("</div>");
        } else {
            out.println("<table>");
            out.println("<tr><th>Параметр</th><th>Значення</th></tr>");

            while (paramNames.hasMoreElements()) {
                String name = paramNames.nextElement();
                String value = context.getInitParameter(name);
                out.println("<tr><td><strong>" + name + "</strong></td><td>" + value + "</td></tr>");
            }

            out.println("</table>");
        }
    }

    /**
     * Форма управління атрибутами
     */
    private void displayManagementForm(PrintWriter out, HttpServletRequest request) {
        out.println("<h2>🔧 Управління Атрибутами:</h2>");

        out.println("<div class='form-section'>");
        out.println("<h3>1. Додати атрибут:</h3>");
        out.println("<form method='post'>");
        out.println("<input type='hidden' name='action' value='setAttribute'>");
        out.println("<div style='display: flex; gap: 10px;'>");
        out.println("<input type='text' name='key' placeholder='Назва' style='flex: 1;' required>");
        out.println("<input type='text' name='value' placeholder='Значення' style='flex: 1;' required>");
        out.println("<button type='submit'>Додати</button>");
        out.println("</div>");
        out.println("</form>");
        out.println("</div>");

        out.println("<div class='form-section'>");
        out.println("<h3>2. Видалити атрибут:</h3>");
        out.println("<form method='post' style='display: flex; gap: 10px;'>");
        out.println("<input type='hidden' name='action' value='removeAttribute'>");
        out.println("<input type='text' name='key' placeholder='Назва' style='flex: 1;' required>");
        out.println("<button type='submit' style='background-color: #dc3545;'>Видалити</button>");
        out.println("</form>");
        out.println("</div>");

        out.println("<div class='form-section'>");
        out.println("<h3>3. Скинути лічильник:</h3>");
        out.println("<form method='post'>");
        out.println("<input type='hidden' name='action' value='resetCounter'>");
        out.println("<button type='submit' style='background-color: #FFC107; color: #000;'>Скинути Лічильник Відвідувань</button>");
        out.println("</form>");
        out.println("</div>");
    }

    /**
     * Порівняння областей видимості
     */
    private void displayScopeComparison(PrintWriter out) {
        out.println("<h2>📊 Області Видимості (Scopes):</h2>");
        out.println("<table>");
        out.println("<tr><th>Scope</th><th>Об'єкт</th><th>Час життя</th><th>Видимість</th><th>Використання</th></tr>");

        out.println("<tr>");
        out.println("<td><strong>Application</strong></td>");
        out.println("<td>ServletContext</td>");
        out.println("<td>Від запуску до зупинки застосунку</td>");
        out.println("<td>Всі сервлети, всі користувачі</td>");
        out.println("<td>Глобальні налаштування, кеш, лічильники</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<td><strong>Session</strong></td>");
        out.println("<td>HttpSession</td>");
        out.println("<td>Від створення до закриття/таймауту</td>");
        out.println("<td>Всі запити одного користувача</td>");
        out.println("<td>Дані користувача, кошик, аутентифікація</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<td><strong>Request</strong></td>");
        out.println("<td>HttpServletRequest</td>");
        out.println("<td>Один HTTP запит</td>");
        out.println("<td>Поточний запит (включно з forward)</td>");
        out.println("<td>Передача даних між сервлетами/JSP</td>");
        out.println("</tr>");

        out.println("<tr>");
        out.println("<td><strong>Page</strong></td>");
        out.println("<td>PageContext (JSP)</td>");
        out.println("<td>Обробка однієї JSP сторінки</td>");
        out.println("<td>Тільки поточна JSP</td>");
        out.println("<td>Локальні змінні JSP</td>");
        out.println("</tr>");

        out.println("</table>");
    }

    /**
     * Пояснення
     */
    private void displayExplanation(PrintWriter out) {
        out.println("<div class='info'>");
        out.println("<h2>💡 Що таке ServletContext?</h2>");

        out.println("<ul>");
        out.println("<li><strong>Один на застосунок:</strong> Існує єдиний екземпляр для всього веб-застосунку</li>");
        out.println("<li><strong>Спільні дані:</strong> Всі сервлети мають доступ до тих самих атрибутів</li>");
        out.println("<li><strong>Конфігурація:</strong> Доступ до параметрів з web.xml через getInitParameter()</li>");
        out.println("<li><strong>Ресурси:</strong> Доступ до файлів застосунку через getResource()</li>");
        out.println("</ul>");

        out.println("<h3>📋 Типові випадки використання:</h3>");
        out.println("<ul>");
        out.println("<li>Зберігання глобальних налаштувань застосунку</li>");
        out.println("<li>Кешування даних, доступних всім користувачам</li>");
        out.println("<li>Лічильники (загальна кількість відвідувань, користувачів онлайн)</li>");
        out.println("<li>Спільні ресурси (з'єднання з БД, шаблони)</li>");
        out.println("<li>Логування на рівні застосунку</li>");
        out.println("</ul>");

        out.println("<h3>⚠️ Важливі моменти:</h3>");
        out.println("<ul>");
        out.println("<li><strong>Потокобезпека:</strong> ServletContext доступний з кількох потоків - використовуйте синхронізацію!</li>");
        out.println("<li><strong>Пам'ять:</strong> Атрибути живуть весь час роботи застосунку - не зберігайте великі об'єкти</li>");
        out.println("<li><strong>Читання/Запис:</strong> getInitParameter() тільки для читання, setAttribute() для запису</li>");
        out.println("<li><strong>Не для користувачів:</strong> Не зберігайте специфічні дані користувача (використовуйте HttpSession)</li>");
        out.println("</ul>");

        out.println("<h3>💻 Приклад коду:</h3>");
        out.println("<pre style='background-color: #f4f4f4; padding: 15px; border-radius: 4px; overflow-x: auto;'>");
        out.println("// Отримання контексту");
        out.println("ServletContext context = getServletContext();");
        out.println();
        out.println("// Робота з атрибутами (потребує синхронізації!)");
        out.println("synchronized(this) {");
        out.println("    Integer counter = (Integer) context.getAttribute(\"counter\");");
        out.println("    context.setAttribute(\"counter\", counter + 1);");
        out.println("}");
        out.println();
        out.println("// Читання параметрів з web.xml");
        out.println("String dbUrl = context.getInitParameter(\"databaseUrl\");");
        out.println();
        out.println("// Отримання реального шляху до файлу");
        out.println("String path = context.getRealPath(\"/WEB-INF/config.properties\");");
        out.println("</pre>");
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
                    max-width: 1000px;
                    margin: 0 auto;
                }
                h1 {
                    color: #333;
                    border-bottom: 3px solid #009688;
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
                    background-color: #009688;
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
                input[type='text'] {
                    padding: 10px;
                    border: 1px solid #ddd;
                    border-radius: 4px;
                    font-size: 14px;
                }
                button {
                    background-color: #009688;
                    color: white;
                    padding: 10px 20px;
                    border: none;
                    border-radius: 4px;
                    cursor: pointer;
                    font-size: 14px;
                }
                button:hover {
                    background-color: #00796B;
                }
                a {
                    color: #2196F3;
                    text-decoration: none;
                }
                a:hover {
                    text-decoration: underline;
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
