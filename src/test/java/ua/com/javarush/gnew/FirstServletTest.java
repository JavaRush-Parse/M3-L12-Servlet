package ua.com.javarush.gnew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Тести для FirstServlet.
 * Демонструє:
 * 1. Використання JUnit 5 для тестування сервлетів
 * 2. Мокування (mocking) об'єктів HttpServletRequest та HttpServletResponse
 * 3. Тестування методів doGet та doPost
 * 4. Перевірку генерованого HTML контенту
 */
@DisplayName("Тести для FirstServlet - Базовий Servlet")
class FirstServletTest {

    // Мок об'єкти для request та response
    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    // Об'єкт для тестування
    private FirstServlet servlet;

    // StringWriter для перехоплення виводу
    private StringWriter stringWriter;
    private PrintWriter writer;

    /**
     * Налаштування перед кожним тестом.
     * Ініціалізуємо моки та створюємо екземпляр сервлета.
     */
    @BeforeEach
    void setUp() throws Exception {
        // Ініціалізація Mockito
        MockitoAnnotations.openMocks(this);

        // Створюємо сервлет
        servlet = new FirstServlet();

        // Створюємо StringWriter для перехоплення виводу
        stringWriter = new StringWriter();
        writer = new PrintWriter(stringWriter);

        // Налаштовуємо мок response для повернення нашого writer
        when(response.getWriter()).thenReturn(writer);
    }

    /**
     * Тест методу doGet().
     * Перевіряємо, що сервлет правильно обробляє GET запити.
     */
    @Test
    @DisplayName("Тест GET запиту - повинен повернути HTML сторінку")
    void testDoGet_ShouldReturnHtmlPage() throws Exception {
        // Arrange (Підготовка)
        // Налаштовуємо мок request
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/test-app/first");
        when(request.getQueryString()).thenReturn(null);
        when(request.getProtocol()).thenReturn("HTTP/1.1");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("/test-app");

        // Act (Виконання)
        servlet.doGet(request, response);
        writer.flush();

        // Assert (Перевірка)
        String output = stringWriter.toString();

        // Перевіряємо, що response має правильний content type
        verify(response).setContentType("text/html;charset=UTF-8");

        // Перевіряємо, що вивід містить очікувані елементи
        assertTrue(output.contains("<!DOCTYPE html>"), "Вивід повинен містити DOCTYPE");
        assertTrue(output.contains("<html"), "Вивід повинен містити HTML тег");
        assertTrue(output.contains("Базовий Servlet"), "Вивід повинен містити заголовок");
        assertTrue(output.contains("GET запит"), "Вивід повинен згадувати GET запит");
        assertTrue(output.contains("GET"), "Вивід повинен містити HTTP метод");
        assertTrue(output.contains("/test-app/first"), "Вивід повинен містити URI");

        System.out.println("✅ Тест doGet пройдено успішно!");
    }

    /**
     * Тест методу doPost().
     * Перевіряємо, що сервлет правильно обробляє POST запити.
     */
    @Test
    @DisplayName("Тест POST запиту - повинен повернути інформацію про POST")
    void testDoPost_ShouldReturnPostInformation() throws Exception {
        // Arrange
        when(request.getContextPath()).thenReturn("/test-app");

        // Act
        servlet.doPost(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();

        // Перевіряємо встановлення кодування
        verify(request).setCharacterEncoding("UTF-8");
        verify(response).setContentType("text/html;charset=UTF-8");

        // Перевіряємо вміст
        assertTrue(output.contains("POST"), "Вивід повинен згадувати POST");
        assertTrue(output.contains("Базовий Servlet"), "Вивід повинен містити заголовок");

        System.out.println("✅ Тест doPost пройдено успішно!");
    }

    /**
     * Тест з параметрами в URL (query string).
     */
    @Test
    @DisplayName("Тест GET запиту з query string")
    void testDoGetWithQueryString() throws Exception {
        // Arrange
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/test-app/first");
        when(request.getQueryString()).thenReturn("param1=value1&param2=value2");
        when(request.getProtocol()).thenReturn("HTTP/1.1");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("/test-app");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();
        assertTrue(output.contains("param1=value1&param2=value2"),
                "Вивід повинен містити query string");

        System.out.println("✅ Тест з query string пройдено успішно!");
    }

    /**
     * Тест життєвого циклу сервлета - метод init().
     */
    @Test
    @DisplayName("Тест ініціалізації сервлета")
    void testInit() throws ServletException {
        // Act
        servlet.init();

        // Assert
        // Якщо init() не викинув виключення - тест пройдено
        assertNotNull(servlet, "Сервлет повинен бути ініціалізований");

        System.out.println("✅ Тест init() пройдено успішно!");
    }

    /**
     * Тест життєвого циклу сервлета - метод destroy().
     */
    @Test
    @DisplayName("Тест знищення сервлета")
    void testDestroy() {
        // Act
        servlet.destroy();

        // Assert
        // Якщо destroy() не викинув виключення - тест пройдено
        assertNotNull(servlet, "Сервлет все ще існує після destroy()");

        System.out.println("✅ Тест destroy() пройдено успішно!");
    }

    /**
     * Тест на перевірку, що doGet встановлює правильний content type.
     */
    @Test
    @DisplayName("Тест встановлення Content-Type для GET запиту")
    void testContentTypeForGet() throws Exception {
        // Arrange
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/test");
        when(request.getProtocol()).thenReturn("HTTP/1.1");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        // Act
        servlet.doGet(request, response);

        // Assert
        // Перевіряємо, що setContentType був викликаний з правильним параметром
        verify(response, times(1)).setContentType("text/html;charset=UTF-8");

        System.out.println("✅ Тест Content-Type пройдено успішно!");
    }

    /**
     * Тест на перевірку українського кодування.
     */
    @Test
    @DisplayName("Тест підтримки українського кодування")
    void testUkrainianEncoding() throws Exception {
        // Arrange
        when(request.getContextPath()).thenReturn("/test");

        // Act
        servlet.doPost(request, response);
        writer.flush();

        // Assert
        verify(request).setCharacterEncoding("UTF-8");
        verify(response).setContentType("text/html;charset=UTF-8");

        System.out.println("✅ Тест українського кодування пройдено успішно!");
    }
}
