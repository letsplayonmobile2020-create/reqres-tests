package com.example.qatests.steps;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

/**
 * Класс шагов для работы с API JSONPlaceholder.
 * Содержит методы для отправки запросов и валидации ответов.
 * Используется в интеграционных тестах для детализации отчёта Allure.
 */
public class PlaceholderSteps {

    private final String baseUri;
    private final String usersPath;

    /**
     * Конструктор для инициализации шагов с базовым URI и путём к пользователям.
     *
     * @param baseUri   базовый URI API (например, https://jsonplaceholder.typicode.com)
     * @param usersPath путь к ресурсу users (например, /users)
     */
    public PlaceholderSteps(String baseUri, String usersPath) {
        this.baseUri = baseUri;
        this.usersPath = usersPath;
    }

    // --- Методы запросов ---

    /**
     * Отправляет GET‑запрос для получения пользователя по ID.
     *
     * @param userId ID пользователя
     * @return ответ сервера в виде объекта Response
     */
    public Response getUserById(int userId) {
        return RestAssured.given()
                .baseUri(baseUri)
                .log().all()
                .when()
                .get(usersPath + "/" + userId);
    }

    // --- Методы проверок ---

    /**
     * Проверяет, что статус код ответа соответствует ожидаемому.
     *
     * @param response      объект ответа от сервера
     * @param expectedCode  ожидаемый HTTP‑статус код
     */
    public void assertStatusCode(Response response, int expectedCode) {
        response.then().statusCode(expectedCode);
    }

    /**
     * Проверяет, что поле name в ответе соответствует ожидаемому значению.
     *
     * @param response        объект ответа от сервера
     * @param expectedName    ожидаемое значение поля name
     */
    public void assertUserName(Response response, String expectedName) {
        response.then().body("name", equalTo(expectedName));
    }

    /**
     * Проверяет, что ответ соответствует JSON‑схеме из classpath.
     *
     * @param response        объект ответа от сервера
     * @param schemaPath      путь к JSON‑схеме относительно classpath (например, "schemas/user_response.json")
     */
    public void assertJsonSchema(Response response, String schemaPath) {
        response.then().body(matchesJsonSchemaInClasspath(schemaPath));
    }
}