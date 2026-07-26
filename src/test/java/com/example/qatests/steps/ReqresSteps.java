package com.example.qatests.steps;

import com.example.qatests.dtos.LoginRequest;
import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.endpoints.ReqresEndpoints;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Класс шагов для работы с API Reqres.
 * Содержит методы для отправки запросов и валидации ответов.
 * Используется в тестах для формирования детализированного отчёта Allure.
 */
public class ReqresSteps {

    private final String apiKey;

    /**
     * Конструктор для инициализации шагов с API‑ключом.
     *
     * @param apiKey API‑ключ для авторизации запросов
     */
    public ReqresSteps(String apiKey) {
        this.apiKey = apiKey;
    }

    // --- Методы запросов ---

    /**
     * Отправляет GET‑запрос для получения списка пользователей с пагинацией.
     *
     * @param page номер запрашиваемой страницы
     * @return ответ сервера в виде объекта Response
     */
    public Response requestUsersPage(int page) {
        return given()
                .header("x-api-key", apiKey)
                .queryParam("page", page)
                .log().all()
                .when()
                .get(ReqresEndpoints.USERS);
    }

    /**
     * Отправляет POST‑запрос для регистрации пользователя с авторизацией.
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта Response
     */
    public Response registerUser(String email, String password) {
        var payload = new RegisterRequest(email, password);
        return given()
                .header("x-api-key", apiKey)
                .contentType("application/json")
                .log().all()
                .body(payload)
                .when()
                .post(ReqresEndpoints.REGISTER);
    }

    /**
     * Отправляет POST‑запрос для логина пользователя с авторизацией.
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта Response
     */
    public Response loginUser(String email, String password) {
        var payload = new LoginRequest(email, password);
        return given()
                .header("x-api-key", apiKey)
                .contentType("application/json")
                .log().all()
                .body(payload)
                .when()
                .post(ReqresEndpoints.LOGIN);
    }

    /**
     * Отправляет POST‑запрос для регистрации пользователя без авторизации.
     * Используется для негативных проверок (ожидается 401).
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта Response
     */
    public Response registerUserWithoutAuth(String email, String password) {
        var payload = new RegisterRequest(email, password);
        return given()
                .contentType("application/json")
                .log().all()
                .body(payload)
                .when()
                .post(ReqresEndpoints.REGISTER);
    }

    /**
     * Отправляет POST‑запрос для логина пользователя без авторизации.
     * Используется для негативных проверок (ожидается 401).
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта Response
     */
    public Response loginUserWithoutAuth(String email, String password) {
        var payload = new LoginRequest(email, password);
        return given()
                .contentType("application/json")
                .log().all()
                .body(payload)
                .when()
                .post(ReqresEndpoints.LOGIN);
    }

    // --- Методы проверок (новые) ---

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
     * Проверяет, что поле page в ответе соответствует ожидаемому значению.
     *
     * @param response      объект ответа от сервера
     * @param expectedPage  ожидаемое значение страницы
     */
    public void assertPageNumber(Response response, int expectedPage) {
        response.then().body("page", equalTo(expectedPage));
    }

    /**
     * Проверяет, что поле per_page в ответе соответствует ожидаемому значению.
     *
     * @param response        объект ответа от сервера
     * @param expectedPerPage ожидаемое значение per_page
     */
    public void assertPerPage(Response response, int expectedPerPage) {
        response.then().body("per_page", equalTo(expectedPerPage));
    }

    /**
     * Проверяет, что количество элементов в массиве data соответствует ожидаемому.
     *
     * @param response      объект ответа от сервера
     * @param expectedCount ожидаемое количество записей в data
     */
    public void assertDataSize(Response response, int expectedCount) {
        response.then().body("data.size()", equalTo(expectedCount));
    }

    /**
     * Проверяет, что в ответе присутствует поле id (не null).
     *
     * @param response объект ответа от сервера
     */
    public void assertIdPresent(Response response) {
        response.then().body("id", notNullValue());
    }

    /**
     * Проверяет, что в ответе присутствует поле token (не null).
     *
     * @param response объект ответа от сервера
     */
    public void assertTokenPresent(Response response) {
        response.then().body("token", notNullValue());
    }

    /**
     * Проверяет, что в ответе присутствует ошибка 'missing_api_key'.
     *
     * @param response объект ответа от сервера
     */
    public void assertMissingApiKeyError(Response response) {
        response.then().body("error", equalTo("missing_api_key"));
    }
}
