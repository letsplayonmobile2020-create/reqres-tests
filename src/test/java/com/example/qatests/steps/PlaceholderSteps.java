package com.example.qatests.steps;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

/**
 * Класс шагов (Steps) для работы с API JSONPlaceholder.
 * <p>
 * Реализует паттерн Step Object:
 * <ul>
 *     <li>валидация по JSON‑схеме — отдельный сильный блок для портфолио и собеседований
 *         (часто спрашивают, как проверять структуру ответа, а не только отдельные поля);</li>
 *     <li>гибкая инициализация через конструктор — удобно подставлять разные baseUri
 *         для локального запуска и CI (например, при мокировании API);</li>
 *     <li>единые методы проверок — упрощает написание тестов и делает их читаемыми
 *         (в том числе для рекрутеров и на интервью);</li>
 *     <li>прозрачная интеграция с Allure: каждый шаг теста — это один вызов метода из этого класса.</li>
 * </ul>
 * <p>
 * Используется в интеграционных тестах (например, {@link com.example.qatests.tests.PlaceholderIntegrationTests})
 * для сценариев, где нужно проверить не только данные, но и общую структуру JSON.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class PlaceholderSteps {

    /**
     * Базовый URI API (например, https://jsonplaceholder.typicode.com).
     */
    private final String baseUri;

    /**
     * Путь к ресурсу users (например, /users).
     * <p>
     * Вынесен в отдельное поле, чтобы можно было гибко менять эндпоинт
     * без правки всех методов запросов.
     */
    private final String usersPath;

    /**
     * Конструктор для инициализации шагов с базовым URI и путём к пользователям.
     * <p>
     * Такой подход позволяет:
     * <ul>
     *     <li>подставлять разные URL для разных окружений (локально, stage, CI);</li>
     *     <li>легко тестировать моки (mock-серверы) вместо реального API;</li>
     *     <li>переиспользовать класс в разных тестовых сценариях без дублирования кода.</li>
     * </ul>
     *
     * @param baseUri   базовый URI API
     * @param usersPath путь к ресурсу users
     */
    public PlaceholderSteps(String baseUri, String usersPath) {
        this.baseUri = baseUri;
        this.usersPath = usersPath;
    }

    // --- Методы запросов ---

    /**
     * Отправляет GET‑запрос для получения пользователя по ID.
     * <p>
     * Особенности реализации:
     * <ul>
     *     <li>использует {@code baseUri} из конструктора — нет хардкода URL в каждом запросе;</li>
     *     <li>логирует запрос и ответ (уровень логирования управляется через
     *         {@link com.example.qatests.utils.LoggingConfigurator});</li>
     *     <li>формирует полный URL динамически: baseUri + usersPath + /{userId}.</li>
     * </ul>
     *
     * @param userId ID пользователя
     * @return ответ сервера в виде объекта {@link Response}
     */
    public Response getUserById(int userId) {
        return RestAssured.given()
                .baseUri(baseUri)
                .log().all()
                .when()
                .get(usersPath + "/" + userId);
    }

    // --- Методы проверок (Assertions) ---

    /**
     * Проверяет, что статус‑код ответа соответствует ожидаемому значению.
     * <p>
     * Базовая валидация для любого HTTP‑запроса. На собеседованиях часто просят
     * показать именно такой паттерн: отдельный метод проверки статуса, который
     * делает тест чище и понятнее.
     *
     * @param response      объект ответа от сервера
     * @param expectedCode  ожидаемый HTTP‑статус‑код
     */
    public void assertStatusCode(Response response, int expectedCode) {
        response.then().statusCode(expectedCode);
    }

    /**
     * Проверяет, что поле {@code name} в ответе соответствует ожидаемому значению.
     * <p>
     * Пример точечной валидации конкретного поля — простой, но показательный кейс
     * для интервью: видно, как проверяется бизнес‑значение в JSON.
     *
     * @param response        объект ответа от сервера
     * @param expectedName    ожидаемое значение поля name
     */
    public void assertUserName(Response response, String expectedName) {
        response.then().body("name", equalTo(expectedName));
    }

    /**
     * Проверяет, что ответ соответствует JSON‑схеме из classpath.
     * <p>
     * Это один из самых сильных пунктов для портфолио Full Stack QA:
     * <ul>
     *     <li>подтверждает, что структура JSON соответствует контракту API;</li>
     *     <li>ловит регрессии, когда разработчики случайно меняют имена полей или типы данных;</li>
     *     <li>демонстрирует владение инструментами валидации (RestAssured + JsonSchemaValidator);</li>
     *     <li>часто встречается в реальных проектах и на собеседованиях.</li>
     * </ul>
     * <p>
     * Для работы метода в проекте должна лежать JSON‑схема по указанному пути
     * (например, src/test/resources/schemas/user_response.json).
     *
     * @param response   объект ответа от сервера
     * @param schemaPath путь к JSON‑схеме относительно classpath (например, "schemas/user_response.json")
     */
    public void assertJsonSchema(Response response, String schemaPath) {
        response.then().body(matchesJsonSchemaInClasspath(schemaPath));
    }
}