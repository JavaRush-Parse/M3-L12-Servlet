# 🎓 Servlet Example - Навчальний Проект

Комплексний навчальний проект для вивчення **Java Servlets API**. Проект покриває всі основні концепції роботи з сервлетами, від базових до просунутих тем.

## 📚 Що Включено

Цей проект демонструє:

- ✅ **Базові Сервлети** - життєвий цикл, методи doGet/doPost
- ✅ **Робота з Параметрами** - GET/POST параметри, форми
- ✅ **HTTP Сесії** - управління станом користувача
- ✅ **HTTP Cookies** - збереження даних на клієнті
- ✅ **RequestDispatcher** - forward та include
- ✅ **ServletContext** - контекст застосунку
- ✅ **Фільтри (Filters)** - перехоплення запитів
- ✅ **Слухачі (Listeners)** - події життєвого циклу
- ✅ **Тестування** - Unit тести з JUnit 5 та Mockito
- ✅ **Обробка помилок** - власні сторінки помилок

## 🚀 Швидкий Старт

### Вимоги

- **Java**: 11 або новіша версія
- **Maven**: 3.6+
- **Servlet Container**: Apache Tomcat 9+ / Jetty / GlassFish

### Крок 1: Клонування та Збірка

```bash
# Перейти в директорію проекту
cd L12-Servlet-Example

# Збірка проекту
mvn clean package

# Запуск тестів
mvn test
```

### Крок 2: Розгортання

1. **Для Tomcat:**
   ```bash
   # Скопіювати WAR файл в директорію webapps Tomcat
   cp target/L12-Servlet-Example.war $TOMCAT_HOME/webapps/

   # Запустити Tomcat
   $TOMCAT_HOME/bin/catalina.sh run
   ```

2. **Для Maven Jetty Plugin (розробка):**
   ```bash
   # Додайте плагін в pom.xml (опціонально)
   mvn jetty:run
   ```

### Крок 3: Відкрити Застосунок

Відкрийте браузер та перейдіть за адресою:
```
http://localhost:8080/L12-Servlet-Example/
```

## 📂 Структура Проекту

```
L12-Servlet-Example/
│
├── src/
│   ├── main/
│   │   ├── java/ua/com/javarush/gnew/
│   │   │   ├── FirstServlet.java              # Базовий servlet
│   │   │   ├── ParametersServlet.java         # Робота з параметрами
│   │   │   ├── SessionServlet.java            # Управління сесіями
│   │   │   ├── CookieServlet.java             # Робота з cookies
│   │   │   ├── RequestDispatcherServlet.java  # Forward та Include
│   │   │   ├── DispatcherTargetServlet.java   # Цільовий servlet
│   │   │   ├── ServletContextServlet.java     # Контекст застосунку
│   │   │   ├── LoggingFilter.java             # Фільтр логування
│   │   │   └── AppEventListener.java          # Слухач подій
│   │   │
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   └── web.xml                    # Конфігурація
│   │       ├── index.jsp                      # Головна сторінка
│   │       ├── error-404.jsp                  # Сторінка 404
│   │       └── error-500.jsp                  # Сторінка 500
│   │
│   └── test/java/ua/com/javarush/gnew/
│       ├── FirstServletTest.java              # Тести базового servlet
│       └── ParametersServletTest.java         # Тести параметрів
│
├── pom.xml                                    # Maven конфігурація
└── README.md                                  # Цей файл
```

## 🎯 Приклади та Демонстрації

### 1. FirstServlet - Базовий Servlet
**URL:** `/first`

**Що демонструє:**
- Життєвий цикл сервлета (init, service, destroy)
- Методи `doGet()` та `doPost()`
- Робота з `HttpServletRequest` та `HttpServletResponse`
- Генерація HTML відповідей

**Код приклад:**
```java
@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    response.setContentType("text/html;charset=UTF-8");
    PrintWriter out = response.getWriter();
    out.println("<h1>Hello from Servlet!</h1>");
}
```

### 2. ParametersServlet - Робота з Параметрами
**URL:** `/parameters`

**Що демонструє:**
- `getParameter()` - отримання одиночного параметра
- `getParameterValues()` - отримання множинних значень
- `getParameterMap()` - отримання всіх параметрів
- Обробка форм (GET та POST)

**Приклади використання:**
```
GET: /parameters?name=Іван&age=25
POST: форма з полями name, age, hobbies[], country
```

### 3. SessionServlet - HTTP Сесії
**URL:** `/session`

**Що демонструє:**
- Створення та отримання сесії
- Збереження атрибутів у сесії
- Налаштування часу життя сесії
- Інвалідація сесії

**Код приклад:**
```java
HttpSession session = request.getSession(true);
session.setAttribute("userName", "Іван");
session.setMaxInactiveInterval(1800); // 30 хвилин
```

### 4. CookieServlet - HTTP Cookies
**URL:** `/cookies`

**Що демонструє:**
- Створення cookies
- Читання cookies
- Налаштування властивостей (maxAge, path, secure, httpOnly)
- Видалення cookies

**Код приклад:**
```java
Cookie cookie = new Cookie("theme", "dark");
cookie.setMaxAge(60 * 60 * 24 * 365); // 1 рік
cookie.setPath("/");
response.addCookie(cookie);
```

### 5. RequestDispatcherServlet - Диспетчеризація
**URL:** `/dispatcher`

**Що демонструє:**
- `forward()` - переадресація запиту
- `include()` - включення контенту
- Передача атрибутів між сервлетами
- Різниця між forward та sendRedirect

**Код приклад:**
```java
// Forward
request.setAttribute("data", "value");
RequestDispatcher dispatcher = request.getRequestDispatcher("/target");
dispatcher.forward(request, response);

// Include
dispatcher.include(request, response);
```

### 6. ServletContextServlet - Контекст Застосунку
**URL:** `/context`

**Що демонструє:**
- Отримання `ServletContext`
- Глобальні атрибути застосунку
- Параметри ініціалізації з `web.xml`
- Області видимості (Application, Session, Request)

**Код приклад:**
```java
ServletContext context = getServletContext();
context.setAttribute("appCounter", 100);
String param = context.getInitParameter("config");
```

### 7. LoggingFilter - Фільтр Логування
**Автоматично застосовується до всіх запитів**

**Що демонструє:**
- Реалізація інтерфейсу `Filter`
- Перехоплення запитів/відповідей
- Вимірювання часу обробки
- Ланцюжок фільтрів (`FilterChain`)

**Вивід у консоль:**
```
┌─────────────────────────────────────────────────┐
│ 🔵 ВХІДНИЙ ЗАПИТ                                │
├─────────────────────────────────────────────────┤
│ Метод:      GET                                 │
│ URL:        /first                              │
└─────────────────────────────────────────────────┘
```

### 8. AppEventListener - Слухач Подій
**Автоматично реагує на події**

**Що демонструє:**
- `ServletContextListener` - події застосунку
- `HttpSessionListener` - події сесій
- Ініціалізація ресурсів при старті
- Відстеження активних сесій

**Події:**
- Запуск/Зупинка застосунку
- Створення/Знищення сесії

## 🧪 Тестування

Проект включає повний набір Unit тестів з використанням JUnit 5 та Mockito.

### Запуск Тестів

```bash
# Запустити всі тести
mvn test

# Запустити конкретний тестовий клас
mvn test -Dtest=FirstServletTest

# Запустити з детальним виводом
mvn test -X
```

### Приклад Тесту

```java
@Test
@DisplayName("Тест GET запиту")
void testDoGet() throws Exception {
    // Arrange
    when(request.getMethod()).thenReturn("GET");
    when(response.getWriter()).thenReturn(writer);

    // Act
    servlet.doGet(request, response);

    // Assert
    verify(response).setContentType("text/html;charset=UTF-8");
    assertTrue(output.contains("<!DOCTYPE html>"));
}
```

### Покриття Тестами

- ✅ `FirstServlet` - 7 тестів
- ✅ `ParametersServlet` - 7 тестів
- ⚙️ Можна додати тести для інших сервлетів

## ⚙️ Конфігурація (web.xml)

Файл `web.xml` містить всі налаштування застосунку:

```xml
<!-- Реєстрація Listener -->
<listener>
    <listener-class>ua.com.javarush.gnew.AppEventListener</listener-class>
</listener>

<!-- Реєстрація Filter -->
<filter>
    <filter-name>LoggingFilter</filter-name>
    <filter-class>ua.com.javarush.gnew.LoggingFilter</filter-class>
</filter>

<filter-mapping>
    <filter-name>LoggingFilter</filter-name>
    <url-pattern>/*</url-pattern>
</filter-mapping>

<!-- Реєстрація Servlet -->
<servlet>
    <servlet-name>FirstServlet</servlet-name>
    <servlet-class>ua.com.javarush.gnew.FirstServlet</servlet-class>
    <load-on-startup>1</load-on-startup>
</servlet>

<servlet-mapping>
    <servlet-name>FirstServlet</servlet-name>
    <url-pattern>/first</url-pattern>
</servlet-mapping>
```

## 📝 Корисні Команди Maven

```bash
# Очистка та компіляція
mvn clean compile

# Створення WAR файлу
mvn package

# Пропустити тести при збірці
mvn package -DskipTests

# Показати дерево залежностей
mvn dependency:tree

# Перевірка оновлень залежностей
mvn versions:display-dependency-updates
```

## 🐛 Налагодження

### Перегляд Логів

Фільтр `LoggingFilter` логує всі запити в консоль сервера. Перевірте:

- **Tomcat:** `$TOMCAT_HOME/logs/catalina.out`
- **Консоль IDE:** Якщо запускаєте через IDE

### Проблеми та Рішення

**Проблема:** Сторінка не завантажується (404)
```
Рішення: Перевірте, чи правильно вказаний context path.
URL повинен бути: http://localhost:8080/L12-Servlet-Example/
```

**Проблема:** Кирилиця відображається некоректно
```
Рішення: Переконайтеся, що:
1. В servlet встановлено UTF-8 кодування
2. Браузер використовує UTF-8
3. Файли проекту збережені в UTF-8
```

**Проблема:** Тести не запускаються
```
Рішення: Перевірте, чи встановлена Java 11+ та Maven 3.6+
mvn -version
```

## 📖 Рекомендований Порядок Вивчення

1. **Базові концепції:**
   - FirstServlet - основи
   - ParametersServlet - робота з даними

2. **Управління станом:**
   - SessionServlet - сесії
   - CookieServlet - cookies

3. **Просунуті теми:**
   - RequestDispatcherServlet - маршрутизація
   - ServletContextServlet - контекст

4. **Фільтри та слухачі:**
   - LoggingFilter - фільтри
   - AppEventListener - події

5. **Тестування:**
   - Вивчення тестів
   - Написання власних тестів

## 🎓 Навчальні Ресурси

### Офіційна Документація

- [Java Servlet Specification](https://javaee.github.io/servlet-spec/)
- [Oracle Servlet Tutorial](https://docs.oracle.com/javaee/7/tutorial/servlets.htm)

### Додаткові Матеріали

- [Apache Tomcat Documentation](https://tomcat.apache.org/tomcat-9.0-doc/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)

## 🤝 Внесок у Проект

Це навчальний проект для студентів. Якщо ви знайшли помилку або маєте пропозиції:

1. Створіть Issue
2. Запропонуйте Pull Request
3. Поділіться відгуком

## 📄 Ліцензія

Цей проект створений для навчальних цілей і може вільно використовуватися студентами.

## 👨‍💻 Автор 
@swefd

Навчальний проект для студентів JavaRush
Усі коментарі та пояснення українською мовою 🇺🇦

---

**Успіхів у вивченні Java Servlets! 🚀**

Якщо у вас виникли питання, зверніться до викладача або перегляньте докладні коментарі в коді.
