package ua.com.javarush.gnew;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Map;

/**
 * Приклад сервлета для роботи з параметрами запиту.
 * Демонструє:
 * 1. Отримання одиночних параметрів (getParameter)
 * 2. Отримання множинних значень (getParameterValues)
 * 3. Отримання всіх параметрів (getParameterMap, getParameterNames)
 * 4. Обробку форм з різними типами полів
 * 5. Різницю між GET та POST при передачі параметрів
 */
public class ParametersServlet extends HttpServlet {

    /**
     * Обробка GET запитів - параметри передаються через URL
     * Наприклад: /parameters?name=Іван&age=25&hobby=спорт&hobby=музика
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Робота з Параметрами</title>");
            out.println(getStyles());
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>📝 Робота з Параметрами Запиту</h1>");

            // Перевіряємо, чи є параметри
            if (request.getParameterMap().isEmpty()) {
                // Якщо параметрів немає - показуємо форму
                displayForm(out, request);
            } else {
                // Якщо параметри є - показуємо їх
                displayParameters(out, request);
            }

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
     * Обробка POST запитів - параметри передаються в тілі запиту
     * Використовується для форм з великою кількістю даних або чутливою інформацією
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Встановлюємо кодування для коректної роботи з українськими символами
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        try {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='uk'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Результат Обробки Форми</title>");
            out.println(getStyles());
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");

            out.println("<h1>✓ Форма Успішно Оброблена (POST)</h1>");

            displayParameters(out, request);

            out.println("<div class='info'>");
            out.println("<h3>💡 Чому POST для форм?</h3>");
            out.println("<ul>");
            out.println("<li>Параметри не відображаються в URL</li>");
            out.println("<li>Безпечніше для паролів та особистих даних</li>");
            out.println("<li>Немає обмежень на розмір даних</li>");
            out.println("<li>Не зберігається в історії браузера</li>");
            out.println("</ul>");
            out.println("</div>");

            out.println("<p><a href='" + request.getContextPath() + "/parameters'>← Повернутися до форми</a> | ");
            out.println("<a href='" + request.getContextPath() + "'>На головну</a></p>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");

        } finally {
            out.close();
        }
    }

    /**
     * Відображення форми для введення даних
     */
    private void displayForm(PrintWriter out, HttpServletRequest request) {
        out.println("<div class='info'>");
        out.println("<h2>📋 Тестова Форма</h2>");
        out.println("<p>Заповніть форму для демонстрації роботи з параметрами:</p>");
        out.println("</div>");

        out.println("<form method='post' action='" + request.getRequestURI() + "'>");

        out.println("<div class='form-group'>");
        out.println("<label for='name'>Ім'я:</label>");
        out.println("<input type='text' id='name' name='name' placeholder='Введіть ваше ім\\'я' required>");
        out.println("</div>");

        out.println("<div class='form-group'>");
        out.println("<label for='age'>Вік:</label>");
        out.println("<input type='number' id='age' name='age' min='1' max='120' placeholder='Введіть вік'>");
        out.println("</div>");

        out.println("<div class='form-group'>");
        out.println("<label for='email'>Email:</label>");
        out.println("<input type='email' id='email' name='email' placeholder='example@mail.com'>");
        out.println("</div>");

        out.println("<div class='form-group'>");
        out.println("<label>Хобі (можна вибрати кілька):</label>");
        out.println("<div style='margin-left: 20px;'>");
        out.println("<input type='checkbox' id='hobby1' name='hobbies' value='Спорт'>");
        out.println("<label for='hobby1'>Спорт</label><br>");
        out.println("<input type='checkbox' id='hobby2' name='hobbies' value='Музика'>");
        out.println("<label for='hobby2'>Музика</label><br>");
        out.println("<input type='checkbox' id='hobby3' name='hobbies' value='Програмування'>");
        out.println("<label for='hobby3'>Програмування</label><br>");
        out.println("<input type='checkbox' id='hobby4' name='hobbies' value='Читання'>");
        out.println("<label for='hobby4'>Читання</label>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class='form-group'>");
        out.println("<label for='country'>Країна:</label>");
        out.println("<select id='country' name='country'>");
        out.println("<option value=''>-- Виберіть країну --</option>");
        out.println("<option value='UA'>Україна</option>");
        out.println("<option value='PL'>Польща</option>");
        out.println("<option value='DE'>Німеччина</option>");
        out.println("<option value='US'>США</option>");
        out.println("</select>");
        out.println("</div>");

        out.println("<div class='form-group'>");
        out.println("<label for='comments'>Коментарі:</label>");
        out.println("<textarea id='comments' name='comments' rows='4' placeholder='Введіть ваші коментарі...'></textarea>");
        out.println("</div>");

        out.println("<button type='submit'>Відправити (POST)</button>");
        out.println("</form>");

        out.println("<div class='warning' style='margin-top: 20px;'>");
        out.println("<h3>🔍 Спробуйте також GET запит:</h3>");
        out.println("<p>Додайте параметри до URL вручну:</p>");
        out.println("<code>" + request.getRequestURL() + "?name=Іван&age=25&hobbies=Спорт&hobbies=Музика</code>");
        out.println("</div>");
    }

    /**
     * Відображення отриманих параметрів
     */
    private void displayParameters(PrintWriter out, HttpServletRequest request) {
        out.println("<div class='success'>");
        out.println("<h2>📊 Отримані Параметри:</h2>");
        out.println("</div>");

        // Метод 1: Отримання всіх параметрів через Map
        out.println("<h3>1️⃣ Через getParameterMap():</h3>");
        out.println("<table>");
        out.println("<tr><th>Назва параметру</th><th>Значення</th></tr>");

        Map<String, String[]> parameterMap = request.getParameterMap();
        for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
            String paramName = entry.getKey();
            String[] paramValues = entry.getValue();

            if (paramValues.length == 1) {
                out.println("<tr><td><strong>" + paramName + "</strong></td><td>" + paramValues[0] + "</td></tr>");
            } else {
                out.println("<tr><td><strong>" + paramName + "</strong></td><td>[");
                for (int i = 0; i < paramValues.length; i++) {
                    out.print(paramValues[i]);
                    if (i < paramValues.length - 1) out.print(", ");
                }
                out.println("]</td></tr>");
            }
        }
        out.println("</table>");

        // Метод 2: Отримання конкретного параметру
        out.println("<div class='info'>");
        out.println("<h3>2️⃣ Через getParameter() - одиночні значення:</h3>");
        String name = request.getParameter("name");
        String age = request.getParameter("age");
        String email = request.getParameter("email");
        String country = request.getParameter("country");
        String comments = request.getParameter("comments");

        out.println("<ul>");
        if (name != null) out.println("<li><strong>Ім'я:</strong> " + name + "</li>");
        if (age != null) out.println("<li><strong>Вік:</strong> " + age + "</li>");
        if (email != null) out.println("<li><strong>Email:</strong> " + email + "</li>");
        if (country != null) out.println("<li><strong>Країна:</strong> " + country + "</li>");
        if (comments != null) out.println("<li><strong>Коментарі:</strong> " + comments + "</li>");
        out.println("</ul>");
        out.println("</div>");

        // Метод 3: Отримання множинних значень
        String[] hobbies = request.getParameterValues("hobbies");
        if (hobbies != null && hobbies.length > 0) {
            out.println("<div class='warning'>");
            out.println("<h3>3️⃣ Через getParameterValues() - множинні значення:</h3>");
            out.println("<p><strong>Хобі:</strong></p>");
            out.println("<ul>");
            for (String hobby : hobbies) {
                out.println("<li>" + hobby + "</li>");
            }
            out.println("</ul>");
            out.println("</div>");
        }

        // Метод 4: Перелік всіх назв параметрів
        out.println("<h3>4️⃣ Через getParameterNames() - всі назви:</h3>");
        out.println("<p><strong>Список всіх параметрів:</strong> ");
        Enumeration<String> paramNames = request.getParameterNames();
        boolean first = true;
        while (paramNames.hasMoreElements()) {
            if (!first) out.print(", ");
            out.print("<code>" + paramNames.nextElement() + "</code>");
            first = false;
        }
        out.println("</p>");

        // Додаткова інформація про запит
        out.println("<div class='info'>");
        out.println("<h3>📌 Метадані запиту:</h3>");
        out.println("<ul>");
        out.println("<li><strong>HTTP Метод:</strong> " + request.getMethod() + "</li>");
        out.println("<li><strong>Content-Type:</strong> " + request.getContentType() + "</li>");
        out.println("<li><strong>Query String:</strong> " +
                (request.getQueryString() != null ? request.getQueryString() : "відсутня (POST запит)") + "</li>");
        out.println("<li><strong>Кількість параметрів:</strong> " + request.getParameterMap().size() + "</li>");
        out.println("</ul>");
        out.println("</div>");
    }

    /**
     * CSS стилі для сторінки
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
                    border-bottom: 3px solid #4CAF50;
                    padding-bottom: 10px;
                }
                h2 {
                    color: #666;
                    margin-top: 25px;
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
                    background-color: #4CAF50;
                    color: white;
                }
                tr:nth-child(even) {
                    background-color: #f2f2f2;
                }
                .form-group {
                    margin: 15px 0;
                }
                label {
                    display: block;
                    margin-bottom: 5px;
                    font-weight: bold;
                    color: #555;
                }
                input[type='text'],
                input[type='number'],
                input[type='email'],
                select,
                textarea {
                    width: 100%;
                    padding: 10px;
                    border: 1px solid #ddd;
                    border-radius: 4px;
                    box-sizing: border-box;
                    font-size: 14px;
                }
                input[type='checkbox'] {
                    margin-right: 8px;
                }
                button {
                    background-color: #4CAF50;
                    color: white;
                    padding: 12px 30px;
                    border: none;
                    border-radius: 4px;
                    cursor: pointer;
                    font-size: 16px;
                    margin-top: 15px;
                }
                button:hover {
                    background-color: #45a049;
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
