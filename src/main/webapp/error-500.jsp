<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 - Внутрішня помилка сервера</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }

        .error-container {
            background-color: white;
            padding: 60px 40px;
            border-radius: 16px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            text-align: center;
            max-width: 700px;
        }

        .error-code {
            font-size: 120px;
            font-weight: bold;
            color: #f5576c;
            margin: 0;
            line-height: 1;
        }

        h1 {
            color: #333;
            font-size: 2em;
            margin: 20px 0;
        }

        p {
            color: #666;
            font-size: 1.1em;
            line-height: 1.6;
            margin: 15px 0;
        }

        .details {
            background-color: #fff3f3;
            padding: 20px;
            border-radius: 8px;
            margin: 25px 0;
            text-align: left;
            border: 1px solid #ffcccc;
        }

        .details p {
            margin: 8px 0;
            font-size: 0.95em;
        }

        .details strong {
            color: #d63031;
        }

        .error-message {
            background-color: #f8f9fa;
            padding: 15px;
            border-radius: 6px;
            margin-top: 10px;
            font-family: 'Courier New', monospace;
            font-size: 0.9em;
            color: #c0392b;
            word-break: break-all;
        }

        .home-button {
            display: inline-block;
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: white;
            padding: 15px 40px;
            border-radius: 8px;
            text-decoration: none;
            font-size: 1.1em;
            font-weight: 600;
            margin-top: 20px;
            transition: transform 0.2s;
        }

        .home-button:hover {
            transform: scale(1.05);
        }

        .emoji {
            font-size: 80px;
            margin-bottom: 20px;
        }

        .tips {
            background-color: #e7f3ff;
            padding: 20px;
            border-radius: 8px;
            margin: 25px 0;
            text-align: left;
            border-left: 4px solid #2196F3;
        }

        .tips h3 {
            color: #333;
            margin-bottom: 10px;
        }

        .tips ul {
            margin: 10px 0;
            padding-left: 20px;
        }

        .tips li {
            margin: 8px 0;
            color: #555;
        }
    </style>
</head>
<body>
<div class="error-container">
    <div class="emoji">❌</div>
    <div class="error-code">500</div>
    <h1>Внутрішня помилка сервера</h1>
    <p>На жаль, під час обробки вашого запиту сталася помилка.</p>
    <p>Ми вже працюємо над її виправленням!</p>

    <div class="details">
        <p><strong>Запитуваний URL:</strong> <%= request.getAttribute("javax.servlet.error.request_uri") %></p>
        <p><strong>Метод:</strong> <%= request.getMethod() %></p>
        <p><strong>Час:</strong> <%= new java.util.Date() %></p>

        <%
            // Отримуємо інформацію про виключення
            Throwable throwable = (Throwable) request.getAttribute("javax.servlet.error.exception");
            if (throwable != null) {
        %>
        <p><strong>Тип помилки:</strong> <%= throwable.getClass().getSimpleName() %></p>
        <div class="error-message">
            <%= throwable.getMessage() != null ? throwable.getMessage() : "Немає додаткової інформації" %>
        </div>
        <%
            }
        %>
    </div>

    <div class="tips">
        <h3>💡 Що робити?</h3>
        <ul>
            <li>Спробуйте оновити сторінку (F5)</li>
            <li>Перевірте правильність введених даних</li>
            <li>Поверніться на головну сторінку і спробуйте знову</li>
            <li>Якщо помилка повторюється - зверніться до адміністратора</li>
        </ul>
    </div>

    <a href="<%= request.getContextPath() %>/" class="home-button">🏠 На головну</a>
</div>
</body>
</html>
