package com.example.qatests.steps;

import com.example.qatests.dtos.LoginRequest;
import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.endpoints.ReqresEndpoints;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Класс шагов (Steps) для работы с API Reqres.
 * <p>
 * Реализует паттерн Page Object в упрощённой форме (Step Object). Класс закрывает сразу несколько пунктов твоего плана:
 * <ul>
 *     <li>инкапсуляция HTTP‑запросов (REST + DTO) — чистая архитектура автотестов;</li>
 *     <li>единые методы валидации — проще поддерживать и переиспользовать в разных тестах;</li>
 *     <li>удобная интеграция с Allure: каждый шаг теста вызывает один метод из этого класса;</li>
 *     <li>разделение позитивных и негативных сценариев (с/без авторизации) — база для regression‑набора;</li>
 *     <li>прозрачность для интервьюера: видно, где запрос, где проверка, и как они связаны.</li>
 * </ul>
 * <p>
 * Используется в тестовых классах (например, {@link com.example.qatests.tests.ReqresSmokeTests})
 * через поле {@code protected ReqresSteps steps}, инициализируемое в {@code @BeforeEach}.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class ReqresSteps {

    /**
     * API‑ключ, необходимый для авторизации запросов к Reqres.
     */
    private final String apiKey;

    /**
     * Конструктор для инициализации шагов с API‑ключом.
     * <p>
     * Ключ передаётся из базового тестового класса ({@link com.example.qatests.tests.BaseReqresTest})
     * и используется во всех запросах, требующих авторизации.
     *
     * @param apiKey API‑ключ для авторизации запросов
     */
    public ReqresSteps(String apiKey) {
        this.apiKey = apiKey;
    }

    // --- Методы запросов ---

    /**
     * Отправляет GET‑запрос для получения списка пользователей с пагинацией.
     * <p>
     * Включает:
     * <ul>
     *     <li>заголовок {@code x-api-key} с ключом авторизации;</li>
     *     <li>query‑параметр {@code page} для выбора страницы;</li>
     *     <li>логирование запроса/ответа (в зависимости от настройки {@link io.restassured.config.LogConfig}).</li>
     * </ul>
     *
     * @param page номер запрашиваемой страницы
     * @return ответ сервера в виде объекта {@link Response}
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
     * <p>
     * Использует DTO {@link RegisterRequest} для формирования тела запроса.
     * Это демонстрирует умение работать с сериализацией JSON и чистыми моделями данных —
     * такой подход часто спрашивают на собеседованиях.
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта {@link Response}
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
     * <p>
     * Аналогично регистрации: использует DTO {@link LoginRequest},
     * добавляет заголовок авторизации и отправляет запрос.
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта {@link Response}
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
     * <p>
     * Используется для негативных проверок: ожидается ответ 401 с ошибкой
     * {@code missing_api_key}. Отсутствие заголовка {@code x-api-key} — ключевой момент.
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта {@link Response}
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
     * <p>
     * Аналогичен предыдущему методу: нет заголовка авторизации, ожидается 401.
     * Позволяет покрыть негативные сценарии для обоих основных эндпоинтов API.
     *
     * @param email    email пользователя
     * @param password пароль пользователя
     * @return ответ сервера в виде объекта {@link Response}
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

    // --- Методы проверок (Assertions) ---

    /**
     * Проверяет, что статус‑код ответа соответствует ожидаемому значению.
     * <p>
     * Базовая валидация любого HTTP‑запроса. На собеседовании часто просят
     * показать, как проверяется статус, и этот метод — готовый пример.
     *
     * @param response      объект ответа от сервера
     * @param expectedCode  ожидаемый HTTP‑статус‑код
     */
    public void assertStatusCode(Response response, int expectedCode) {
        response.then().statusCode(expectedCode);
    }

    /**
     * Проверяет, что поле {@code page} в ответе соответствует ожидаемому значению.
     * <p>
     * Валидирует пагинацию — важный сценарий для API‑тестов.
     *
     * @param response      объект ответа от сервера
     * @param expectedPage  ожидаемое значение страницы
     */
    public void assertPageNumber(Response response, int expectedPage) {
        response.then().body("page", equalTo(expectedPage));
    }

    /**
     * Проверяет, что поле {@code per_page} в ответе соответствует ожидаемому значению.
     * <p>
     * Подтверждает, что API возвращает корректный размер страницы.
     *
     * @param response        объект ответа от сервера
     * @param expectedPerPage ожидаемое значение per_page
     */
    public void assertPerPage(Response response, int expectedPerPage) {
        response.then().body("per_page", equalTo(expectedPerPage));
    }

    /**
     * Проверяет, что количество элементов в массиве {@code data} соответствует ожидаемому.
     * <p>
     * Гарантирует, что пагинация возвращает ровно столько записей, сколько заявлено.
     *
     * @param response      объект ответа от сервера
     * @param expectedCount ожидаемое количество записей в data
     */
    public void assertDataSize(Response response, int expectedCount) {
        response.then().body("data.size()", equalTo(expectedCount));
    }

    /**
     * Проверяет, что в ответе присутствует поле {@code id} и оно не равно null.
     * <p>
     * Часто требуется в позитивных тестах регистрации, чтобы убедиться,
     * что сервер создал ресурс и присвоил ему идентификатор.
     *
     * @param response объект ответа от сервера
     */
    public void assertIdPresent(Response response) {
        response.then().body("id", notNullValue());
    }

    /**
     * Проверяет, что в ответе присутствует поле {@code token} и оно не равно null.
     * <p>
     * Ключевая проверка для сценариев авторизации: сервер должен вернуть токен
     * при успешном логине.
     *
     * @param response объект ответа от сервера
     */
    public void assertTokenPresent(Response response) {
        response.then().body("token", notNullValue());
    }

    /**
     * Проверяет, что в ответе присутствует ошибка {@code missing_api_key}.
     * <p>
     * Специфичная проверка для негативных сценариев: подтверждает, что API корректно
     * отклоняет запросы без ключа авторизации.
     *
     * @param response объект ответа от сервера
     */
    public void assertMissingApiKeyError(Response response) {
        response.then().body("error", equalTo("missing_api_key"));
    }
}