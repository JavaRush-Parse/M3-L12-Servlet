package ua.com.javarush.gnew;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Тести для ParametersServlet.
 * Демонструє тестування сервлета, який працює з параметрами запиту.
 */
@DisplayName("Тести для ParametersServlet - Робота з Параметрами")
class ParametersServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private ParametersServlet servlet;
    private StringWriter stringWriter;
    private PrintWriter writer;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        servlet = new ParametersServlet();
        stringWriter = new StringWriter();
        writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);
    }

    /**
     * Тест GET запиту без параметрів - повинен показати форму.
     */
    @Test
    @DisplayName("GET без параметрів - повинен показати форму")
    void testDoGetWithoutParameters_ShouldShowForm() throws Exception {
        // Arrange
        when(request.getParameterMap()).thenReturn(new HashMap<>());
        when(request.getRequestURI()).thenReturn("/parameters");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();
        verify(response).setContentType("text/html;charset=UTF-8");

        assertTrue(output.contains("<form"), "Вивід повинен містити форму");
        assertTrue(output.contains("method='post'"), "Форма повинна використовувати POST");
        assertTrue(output.contains("Тестова Форма"), "Форма повинна мати заголовок");

        System.out.println("✅ Тест GET без параметрів пройдено!");
    }

    /**
     * Тест GET запиту з одиночним параметром.
     */
    @Test
    @DisplayName("GET з одиночним параметром")
    void testDoGetWithSingleParameter() throws Exception {
        // Arrange
        Map<String, String[]> paramMap = new HashMap<>();
        paramMap.put("name", new String[]{"Іван"});

        when(request.getParameterMap()).thenReturn(paramMap);
        when(request.getParameter("name")).thenReturn("Іван");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/parameters");
        when(request.getQueryString()).thenReturn("name=Іван");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();
        assertTrue(output.contains("Іван"), "Вивід повинен містити значення параметра");
        assertTrue(output.contains("name"), "Вивід повинен містити назву параметра");
        assertTrue(output.contains("Отримані Параметри"), "Вивід повинен показати параметри");

        System.out.println("✅ Тест GET з параметром пройдено!");
    }

    /**
     * Тест GET запиту з множинними значеннями одного параметра.
     */
    @Test
    @DisplayName("GET з множинними значеннями параметра")
    void testDoGetWithMultipleValues() throws Exception {
        // Arrange
        Map<String, String[]> paramMap = new HashMap<>();
        paramMap.put("hobbies", new String[]{"Спорт", "Музика", "Програмування"});

        when(request.getParameterMap()).thenReturn(paramMap);
        when(request.getParameterValues("hobbies"))
                .thenReturn(new String[]{"Спорт", "Музика", "Програмування"});
        when(request.getRequestURI()).thenReturn("/parameters");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();
        assertTrue(output.contains("Спорт"), "Вивід повинен містити перше хобі");
        assertTrue(output.contains("Музика"), "Вивід повинен містити друге хобі");
        assertTrue(output.contains("Програмування"), "Вивід повинен містити третє хобі");
        assertTrue(output.contains("getParameterValues"), "Вивід повинен згадувати метод для множинних значень");

        System.out.println("✅ Тест GET з множинними значеннями пройдено!");
    }

    /**
     * Тест POST запиту з даними форми.
     */
    @Test
    @DisplayName("POST з даними форми")
    void testDoPostWithFormData() throws Exception {
        // Arrange
        Map<String, String[]> paramMap = new HashMap<>();
        paramMap.put("name", new String[]{"Олександр"});
        paramMap.put("age", new String[]{"25"});
        paramMap.put("email", new String[]{"oleksandr@example.com"});

        when(request.getParameterMap()).thenReturn(paramMap);
        when(request.getParameter("name")).thenReturn("Олександр");
        when(request.getParameter("age")).thenReturn("25");
        when(request.getParameter("email")).thenReturn("oleksandr@example.com");
        when(request.getMethod()).thenReturn("POST");
        when(request.getContentType()).thenReturn("application/x-www-form-urlencoded");
        when(request.getRequestURI()).thenReturn("/parameters");

        // Act
        servlet.doPost(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();

        verify(request).setCharacterEncoding("UTF-8");
        verify(response).setContentType("text/html;charset=UTF-8");

        assertTrue(output.contains("Олександр"), "Вивід повинен містити ім'я");
        assertTrue(output.contains("25"), "Вивід повинен містити вік");
        assertTrue(output.contains("oleksandr@example.com"), "Вивід повинен містити email");
        assertTrue(output.contains("POST"), "Вивід повинен згадувати POST");

        System.out.println("✅ Тест POST з формою пройдено!");
    }

    /**
     * Тест на перевірку методу getParameterMap().
     */
    @Test
    @DisplayName("Тест getParameterMap()")
    void testGetParameterMap() throws Exception {
        // Arrange
        Map<String, String[]> paramMap = new HashMap<>();
        paramMap.put("param1", new String[]{"value1"});
        paramMap.put("param2", new String[]{"value2"});
        paramMap.put("param3", new String[]{"value3"});

        when(request.getParameterMap()).thenReturn(paramMap);
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/parameters");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();

        assertTrue(output.contains("getParameterMap"), "Вивід повинен згадувати getParameterMap");
        assertTrue(output.contains("param1"), "Вивід повинен містити param1");
        assertTrue(output.contains("param2"), "Вивід повинен містити param2");
        assertTrue(output.contains("param3"), "Вивід повинен містити param3");
        assertTrue(output.contains("value1"), "Вивід повинен містити value1");

        System.out.println("✅ Тест getParameterMap пройдено!");
    }

    /**
     * Тест перевірки кількості параметрів.
     */
    @Test
    @DisplayName("Тест підрахунку кількості параметрів")
    void testParameterCount() throws Exception {
        // Arrange
        Map<String, String[]> paramMap = new HashMap<>();
        paramMap.put("name", new String[]{"Тест"});
        paramMap.put("age", new String[]{"30"});
        paramMap.put("city", new String[]{"Київ"});

        when(request.getParameterMap()).thenReturn(paramMap);
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/parameters");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();
        assertTrue(output.contains("Кількість параметрів") || output.contains("3"),
                "Вивід повинен показати кількість параметрів");

        System.out.println("✅ Тест підрахунку параметрів пройдено!");
    }

    /**
     * Тест обробки спеціальних символів в параметрах.
     */
    @Test
    @DisplayName("Тест обробки спеціальних символів")
    void testSpecialCharactersInParameters() throws Exception {
        // Arrange
        Map<String, String[]> paramMap = new HashMap<>();
        paramMap.put("message", new String[]{"Привіт, світ! <>&\""});

        when(request.getParameterMap()).thenReturn(paramMap);
        when(request.getParameter("message")).thenReturn("Привіт, світ! <>&\"");
        when(request.getRequestURI()).thenReturn("/parameters");

        // Act
        servlet.doGet(request, response);
        writer.flush();

        // Assert
        String output = stringWriter.toString();
        assertTrue(output.contains("message"), "Вивід повинен містити параметр message");

        System.out.println("✅ Тест спеціальних символів пройдено!");
    }
}
