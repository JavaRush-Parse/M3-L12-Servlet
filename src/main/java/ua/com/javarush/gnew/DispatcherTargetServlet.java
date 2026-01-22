package ua.com.javarush.gnew;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Цільовий сервлет для демонстрації роботи RequestDispatcher.
 * Цей сервлет отримує запити, переадресовані через forward() або include().
 */
public class DispatcherTargetServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Перевіряємо, чи це include, чи forward
            Object includeAttribute = request.getAttribute("javax.servlet.include.request_uri");
            boolean isInclude = (includeAttribute != null);

            if (isInclude) {
                // Це include - виводимо тільки частину контенту
                handleInclude(request, out);
            } else {
                // Це forward - виводимо повну сторінку
                handleForward(request, out);
            }

        } finally {
            out.close();
        }
    }

    /**
     * Обробка forward - виводимо повну HTML сторінку
     */
    private void handleForward(HttpServletRequest request, PrintWriter out) {
        // Отримуємо атрибути, передані з попереднього сервлета
        String message = (String) request.getAttribute("message");
        String originalServlet = (String) request.getAttribute("originalServlet");
        Long forwardTime = (Long) request.getAttribute("forwardTime");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='uk'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Цільовий Сервлет - Forward</title>");
        out.println(getStyles());
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");

        out.println("<h1>🎯 Цільовий Сервлет (DispatcherTargetServlet)</h1>");

        out.println("<div class='success'>");
        out.println("<h2>✓ Запит успішно переадресовано (Forward)!</h2>");
        out.println("<p>Цей контент згенеровано цільовим сервлетом.</p>");
        out.println("</div>");

        out.println("<h2>📦 Отримані атрибути:</h2>");
        out.println("<table>");
        out.println("<tr><th>Атрибут</th><th>Значення</th></tr>");

        if (message != null) {
            out.println("<tr><td><strong>message</strong></td><td>" + message + "</td></tr>");
        }
        if (originalServlet != null) {
            out.println("<tr><td><strong>originalServlet</strong></td><td>" + originalServlet + "</td></tr>");
        }
        if (forwardTime != null) {
            out.println("<tr><td><strong>forwardTime</strong></td><td>" + forwardTime + "</td></tr>");
            out.println("<tr><td><strong>processingTime</strong></td><td>" +
                    (System.currentTimeMillis() - forwardTime) + " мс</td></tr>");
        }
        out.println("</table>");

        out.println("<div class='info'>");
        out.println("<h2>📊 Інформація про запит:</h2>");
        out.println("<ul>");
        out.println("<li><strong>Поточний сервлет:</strong> " + getServletName() + "</li>");
        out.println("<li><strong>Request URI:</strong> " + request.getRequestURI() + "</li>");
        out.println("<li><strong>Оригінальний URI:</strong> " +
                request.getAttribute("javax.servlet.forward.request_uri") + "</li>");
        out.println("<li><strong>HTTP метод:</strong> " + request.getMethod() + "</li>");
        out.println("</ul>");
        out.println("</div>");

        out.println("<div class='warning'>");
        out.println("<h3>💡 Важливо про Forward:</h3>");
        out.println("<ul>");
        out.println("<li>URL в браузері залишився незмінним (перевірте адресний рядок!)</li>");
        out.println("<li>Відбувся тільки 1 HTTP запит</li>");
        out.println("<li>Атрибути успішно передані між сервлетами</li>");
        out.println("<li>Попередній сервлет припинив виконання після forward()</li>");
        out.println("</ul>");
        out.println("</div>");

        out.println("<p><a href='" + request.getContextPath() + "/dispatcher'>← Назад до прикладів</a></p>");

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Обробка include - виводимо тільки частину контенту
     */
    private void handleInclude(HttpServletRequest request, PrintWriter out) {
        String includeMessage = (String) request.getAttribute("includeMessage");

        out.println("<div style='background-color: #e7f3ff; padding: 15px; border: 2px dashed #2196F3; border-radius: 4px;'>");
        out.println("<h3>🎯 Контент з DispatcherTargetServlet:</h3>");

        if (includeMessage != null) {
            out.println("<p><strong>Отримане повідомлення:</strong> " + includeMessage + "</p>");
        }

        out.println("<p>Це частина контенту, яка була включена через include().</p>");
        out.println("<p><strong>Важливо:</strong> Основний сервлет продовжить роботу після цього блоку!</p>");

        out.println("<ul>");
        out.println("<li>Include URI: " + request.getAttribute("javax.servlet.include.request_uri") + "</li>");
        out.println("<li>Servlet Path: " + request.getAttribute("javax.servlet.include.servlet_path") + "</li>");
        out.println("<li>Час: " + System.currentTimeMillis() + "</li>");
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
                    border-bottom: 3px solid #FF5722;
                    padding-bottom: 10px;
                }
                h2 {
                    color: #666;
                    margin-top: 25px;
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
                </style>
                """;
    }
}
