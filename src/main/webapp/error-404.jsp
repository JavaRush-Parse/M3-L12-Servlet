<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 - Сторінку не знайдено</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
            max-width: 600px;
        }

        .error-code {
            font-size: 120px;
            font-weight: bold;
            color: #667eea;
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
            background-color: #f8f9fa;
            padding: 20px;
            border-radius: 8px;
            margin: 25px 0;
            text-align: left;
        }

        .details p {
            margin: 8px 0;
            font-size: 0.95em;
        }

        .details strong {
            color: #333;
        }

        .home-button {
            display: inline-block;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
    </style>
</head>
<body>
<div class="error-container">
    <div class="emoji">🔍</div>
    <div class="error-code">404</div>
    <h1>Сторінку не знайдено</h1>
    <p>На жаль, сторінка, яку ви шукаєте, не існує або була переміщена.</p>

    <div class="details">
        <p><strong>Запитуваний URL:</strong> <%= request.getAttribute("javax.servlet.error.request_uri") %></p>
        <p><strong>Метод:</strong> <%= request.getMethod() %></p>
        <p><strong>Час:</strong> <%= new java.util.Date() %></p>
    </div>

    <p>Можливо, ви хотіли перейти на:</p>
    <ul style="text-align: left; display: inline-block; margin: 15px 0;">
        <li><a href="<%= request.getContextPath() %>/">Головна сторінка</a></li>
        <li><a href="<%= request.getContextPath() %>/first">Базовий Servlet</a></li>
        <li><a href="<%= request.getContextPath() %>/parameters">Параметри запиту</a></li>
        <li><a href="<%= request.getContextPath() %>/session">HTTP Сесії</a></li>
    </ul>

    <a href="<%= request.getContextPath() %>/" class="home-button">🏠 На головну</a>
</div>
</body>
</html>
