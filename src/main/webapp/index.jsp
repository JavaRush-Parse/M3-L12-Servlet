<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.time.LocalDateTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Servlet Example - Навчальний Проект</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 20px;
        }

        .container {
            max-width: 1200px;
            margin: 0 auto;
            background-color: white;
            border-radius: 16px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            overflow: hidden;
        }

        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 40px;
            text-align: center;
        }

        .header h1 {
            font-size: 2.5em;
            margin-bottom: 10px;
            text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
        }

        .header p {
            font-size: 1.2em;
            opacity: 0.95;
        }

        .content {
            padding: 40px;
        }

        .intro {
            background-color: #f8f9fa;
            padding: 25px;
            border-radius: 8px;
            margin-bottom: 30px;
            border-left: 4px solid #667eea;
        }

        .intro h2 {
            color: #333;
            margin-bottom: 15px;
        }

        .intro p {
            color: #666;
            line-height: 1.6;
            margin-bottom: 10px;
        }

        .examples-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 20px;
            margin-top: 30px;
        }

        .example-card {
            background-color: white;
            border: 2px solid #e0e0e0;
            border-radius: 12px;
            padding: 25px;
            transition: all 0.3s ease;
            cursor: pointer;
        }

        .example-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
            border-color: #667eea;
        }

        .example-card h3 {
            color: #333;
            margin-bottom: 10px;
            font-size: 1.3em;
        }

        .example-card .icon {
            font-size: 2.5em;
            margin-bottom: 15px;
        }

        .example-card p {
            color: #666;
            line-height: 1.5;
            margin-bottom: 15px;
        }

        .example-card a {
            display: inline-block;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 10px 20px;
            border-radius: 6px;
            text-decoration: none;
            transition: transform 0.2s;
            font-weight: 600;
        }

        .example-card a:hover {
            transform: scale(1.05);
        }

        .stats {
            background-color: #f8f9fa;
            padding: 20px;
            border-radius: 8px;
            margin-top: 30px;
            text-align: center;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
            gap: 20px;
            margin-top: 15px;
        }

        .stat-item {
            background-color: white;
            padding: 15px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }

        .stat-item .number {
            font-size: 2em;
            font-weight: bold;
            color: #667eea;
        }

        .stat-item .label {
            color: #666;
            font-size: 0.9em;
            margin-top: 5px;
        }

        .footer {
            background-color: #f8f9fa;
            padding: 20px;
            text-align: center;
            color: #666;
            border-top: 1px solid #e0e0e0;
        }

        .badge {
            display: inline-block;
            background-color: #28a745;
            color: white;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 0.8em;
            margin-left: 8px;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="header">
        <h1>🎓 Servlet Example</h1>
        <p>Навчальний проект для вивчення Java Servlets</p>
        <p><%= LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) %></p>
    </div>

    <div class="content">
        <div class="intro">
            <h2>👋 Ласкаво просимо!</h2>
            <p>Цей проект демонструє основні концепції роботи з Java Servlets API.</p>
            <p>Кожен приклад містить детальні пояснення українською мовою та інтерактивні демонстрації.</p>
            <p><strong>Рекомендується:</strong> Вивчати приклади у порядку, що наведений нижче. Кожен приклад базується на знаннях з попередніх тем.</p>
        </div>

        <h2 style="color: #333; margin-bottom: 20px;">📚 Доступні Приклади:</h2>

        <div class="examples-grid">
            <!-- Example 1: Basic Servlet -->
            <div class="example-card">
                <div class="icon">📝</div>
                <h3>1. Базовий Servlet <span class="badge">Початок</span></h3>
                <p>Основи роботи з сервлетами: методи doGet() та doPost(), життєвий цикл, обробка HTTP запитів та відповідей.</p>
                <a href="<%= request.getContextPath() %>/first">Відкрити приклад →</a>
            </div>

            <!-- Example 2: Parameters -->
            <div class="example-card">
                <div class="icon">🔤</div>
                <h3>2. Параметри Запиту</h3>
                <p>Робота з параметрами GET та POST запитів, обробка форм, читання одиночних та множинних значень.</p>
                <a href="<%= request.getContextPath() %>/parameters">Відкрити приклад →</a>
            </div>

            <!-- Example 3: Session -->
            <div class="example-card">
                <div class="icon">🔐</div>
                <h3>3. HTTP Сесії</h3>
                <p>Управління сесіями користувачів, збереження даних між запитами, налаштування часу життя сесії.</p>
                <a href="<%= request.getContextPath() %>/session">Відкрити приклад →</a>
            </div>

            <!-- Example 4: Cookies -->
            <div class="example-card">
                <div class="icon">🍪</div>
                <h3>4. HTTP Cookies</h3>
                <p>Створення та читання cookies, налаштування властивостей, збереження налаштувань користувача.</p>
                <a href="<%= request.getContextPath() %>/cookies">Відкрити приклад →</a>
            </div>

            <!-- Example 5: RequestDispatcher -->
            <div class="example-card">
                <div class="icon">🔄</div>
                <h3>5. RequestDispatcher</h3>
                <p>Переадресація запитів (forward), включення контенту (include), передача атрибутів між сервлетами.</p>
                <a href="<%= request.getContextPath() %>/dispatcher">Відкрити приклад →</a>
            </div>

            <!-- Example 6: ServletContext -->
            <div class="example-card">
                <div class="icon">🌐</div>
                <h3>6. ServletContext</h3>
                <p>Робота з контекстом застосунку, глобальні атрибути, параметри ініціалізації, області видимості.</p>
                <a href="<%= request.getContextPath() %>/context">Відкрити приклад →</a>
            </div>
        </div>

        <%
            // Отримуємо статистику з ServletContext
            ServletContext ctx = request.getServletContext();
            Integer activeSessions = (Integer) ctx.getAttribute("activeSessions");
            Integer totalSessions = (Integer) ctx.getAttribute("totalSessions");
            Integer appVisitCount = (Integer) ctx.getAttribute("appVisitCount");
            Long appStartTime = (Long) ctx.getAttribute("appStartTime");

            if (activeSessions == null) activeSessions = 0;
            if (totalSessions == null) totalSessions = 0;
            if (appVisitCount == null) appVisitCount = 0;

            String uptime = "N/A";
            if (appStartTime != null) {
                long uptimeSeconds = (System.currentTimeMillis() - appStartTime) / 1000;
                long hours = uptimeSeconds / 3600;
                long minutes = (uptimeSeconds % 3600) / 60;
                long seconds = uptimeSeconds % 60;
                uptime = String.format("%d год %d хв %d сек", hours, minutes, seconds);
            }
        %>

        <div class="stats">
            <h2 style="color: #333; margin-bottom: 15px;">📊 Статистика Застосунку</h2>
            <div class="stats-grid">
                <div class="stat-item">
                    <div class="number"><%= activeSessions %></div>
                    <div class="label">Активних сесій</div>
                </div>
                <div class="stat-item">
                    <div class="number"><%= totalSessions %></div>
                    <div class="label">Всього сесій</div>
                </div>
                <div class="stat-item">
                    <div class="number"><%= appVisitCount %></div>
                    <div class="label">Відвідувань</div>
                </div>
                <div class="stat-item">
                    <div class="number" style="font-size: 1.2em;"><%= uptime %></div>
                    <div class="label">Час роботи</div>
                </div>
            </div>
        </div>

        <div class="intro" style="margin-top: 30px;">
            <h2>💡 Додаткові Компоненти</h2>
            <p><strong>Filter:</strong> LoggingFilter автоматично логує всі HTTP запити в консоль сервера. Перевірте логи!</p>
            <p><strong>Listener:</strong> AppEventListener відстежує події застосунку (запуск/зупинка) та сесій (створення/знищення).</p>
            <p><strong>Конфігурація:</strong> Всі налаштування знаходяться в <code>web.xml</code></p>
        </div>
    </div>

    <div class="footer">
        <p>Навчальний проект для студентів JavaRush</p>
        <p>Усі приклади містять детальні коментарі українською мовою 🇺🇦</p>
    </div>
</div>
</body>
</html>
