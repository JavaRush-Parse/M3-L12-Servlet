package ua.com.javarush.gnew;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Базовий приклад сервлета, який демонструє:
 * 1. Обробку GET запитів (метод doGet)
 * 2. Обробку POST запитів (метод doPost)
 * 3. Роботу з об'єктами HttpServletRequest та HttpServletResponse
 * 4. Генерацію HTML відповіді
 *
 * Життєвий цикл сервлета:
 * 1. init() - викликається один раз при завантаженні сервлета
 * 2. service() - викликається для кожного запиту (делегує до doGet/doPost)
 * 3. destroy() - викликається один раз перед видаленням сервлета
 */
public class FirstServlet extends HttpServlet {

    /**
     * Метод ініціалізації сервлета.
     * Викликається один раз при створенні екземпляру сервлета.
     * Використовується для підготовки ресурсів (з'єднання з БД, конфігурація тощо).
     */
    @Override
    public void init() throws ServletException {
        super.init();
        System.out.println("FirstServlet ініціалізовано: " + LocalDateTime.now());
    }

    /**
     * Обробка GET запитів.
     * GET використовується для отримання даних від сервера.
     * Параметри передаються через URL (query string).
     *
     * @param request  об'єкт запиту, містить інформацію про HTTP запит
     * @param response об'єкт відповіді, використовується для відправки даних клієнту
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Встановлюємо тип контенту відповіді
        response.setContentType("text/html;charset=UTF-8");

        // Отримуємо writer для запису відповіді
        PrintWriter out = response.getWriter();

        try {
            // Поточний час
            String currentTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));

            // Інформація про запит
            String method = request.getMethod();
            String requestURI = request.getRequestURI();
            String queryString = request.getQueryString();

            // Генеруємо HTML відповідь
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Базовий Servlet - GET запит</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; background-color: #f0f0f0; }");
            out.println(".container { background-color: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }");
            out.println("h1 { color: #333; }");
            out.println("h2 { color: #666; border-bottom: 2px solid #4CAF50; padding-bottom: 5px; }");
            out.println(".info { background-color: #e7f3ff; padding: 15px; border-left: 4px solid #2196F3; margin: 10px 0; }");
            out.println(".success { background-color: #d4edda; padding: 15px; border-left: 4px solid #28a745; margin: 10px 0; }");
            out.println("table { border-collapse: collapse; width: 100%; margin: 20px 0; }");
            out.println("th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
            out.println("th { background-color: #4CAF50; color: white; }");
            out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
            out.println("a { color: #2196F3; text-decoration: none; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🎓 Базовий Servlet - Приклад обробки GET запиту</h1>");

            out.println("<div class='success'>");
            out.println("<strong>✓ Сервлет успішно обробив GET запит!</strong>");
            out.println("</div>");

            out.println("<h2>📊 Інформація про запит:</h2>");
            out.println("<table>");
            out.println("<tr><th>Параметр</th><th>Значення</th></tr>");
            out.println("<tr><td>HTTP Метод</td><td><strong>" + method + "</strong></td></tr>");
            out.println("<tr><td>URI запиту</td><td>" + requestURI + "</td></tr>");
            out.println("<tr><td>Query String</td><td>" + (queryString != null ? queryString : "відсутній") + "</td></tr>");
            out.println("<tr><td>Час обробки</td><td>" + currentTime + "</td></tr>");
            out.println("<tr><td>Протокол</td><td>" + request.getProtocol() + "</td></tr>");
            out.println("<tr><td>Сервер</td><td>" + request.getServerName() + ":" + request.getServerPort() + "</td></tr>");
            out.println("</table>");

            out.println("<div class='info'>");
            out.println("<h3>💡 Що таке GET запит?</h3>");
            out.println("<p><strong>GET</strong> - це HTTP метод для отримання даних від сервера. Особливості:</p>");
            out.println("<ul>");
            out.println("<li>Параметри передаються в URL (після символу ?)</li>");
            out.println("<li>Запит можна зберегти в закладки</li>");
            out.println("<li>Запит кешується браузером</li>");
            out.println("<li>Має обмеження на довжину URL (~2000 символів)</li>");
            out.println("<li>НЕ використовується для передачі чутливих даних</li>");
            out.println("</ul>");
            out.println("</div>");

            out.println("<h2>🔗 Навігація:</h2>");
            out.println("<p><a href='" + request.getContextPath() + "'>← На головну</a> | ");
            out.println("<a href='" + request.getContextPath() + "/parameters'>Приклад з параметрами →</a></p>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

        } finally {
            // Завжди закриваємо writer
            out.close();
        }
    }

    /**
     * Обробка POST запитів.
     * POST використовується для відправки даних на сервер (форми, файли тощо).
     * Дані передаються в тілі запиту, а не в URL.
     *
     * @param request  об'єкт запиту
     * @param response об'єкт відповіді
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Встановлюємо кодування для коректної роботи з українськими символами
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        try {
            String currentTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));

            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Базовий Servlet - POST запит</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; background-color: #f0f0f0; }");
            out.println(".container { background-color: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }");
            out.println("h1 { color: #333; }");
            out.println("h2 { color: #666; border-bottom: 2px solid #FF9800; padding-bottom: 5px; }");
            out.println(".warning { background-color: #fff3cd; padding: 15px; border-left: 4px solid #FF9800; margin: 10px 0; }");
            out.println(".info { background-color: #e7f3ff; padding: 15px; border-left: 4px solid #2196F3; margin: 10px 0; }");
            out.println("a { color: #2196F3; text-decoration: none; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>🎓 Базовий Servlet - Приклад обробки POST запиту</h1>");

            out.println("<div class='warning'>");
            out.println("<strong>⚠ POST запит отримано!</strong><br>");
            out.println("Час обробки: " + currentTime);
            out.println("</div>");

            out.println("<div class='info'>");
            out.println("<h3>💡 Що таке POST запит?</h3>");
            out.println("<p><strong>POST</strong> - це HTTP метод для відправки даних на сервер. Особливості:</p>");
            out.println("<ul>");
            out.println("<li>Дані передаються в тілі запиту, не відображаються в URL</li>");
            out.println("<li>Немає обмежень на розмір даних</li>");
            out.println("<li>Не кешується браузером</li>");
            out.println("<li>Не зберігається в історії браузера</li>");
            out.println("<li>Використовується для форм, завантаження файлів, API запитів</li>");
            out.println("<li>Безпечніший для передачі чутливих даних</li>");
            out.println("</ul>");
            out.println("</div>");

            out.println("<h2>📝 Приклад використання:</h2>");
            out.println("<p>POST запити зазвичай відправляються з HTML форм або через JavaScript (fetch, XMLHttpRequest).</p>");
            out.println("<p>Детальніше про роботу з параметрами форм дивіться в <a href='"
                    + request.getContextPath() + "/parameters'>прикладі з параметрами</a>.</p>");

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
     * Метод знищення сервлета.
     * Викликається один раз перед видаленням сервлета з пам'яті.
     * Використовується для звільнення ресурсів (закриття з'єднань, файлів тощо).
     */
    @Override
    public void destroy() {
        System.out.println("FirstServlet знищено: " + LocalDateTime.now());
        super.destroy();
    }
}
