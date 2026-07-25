package com.example.qatests.tests;

import com.example.qatests.utils.DatabaseHelper;
import com.example.qatests.config.Config;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Интеграционные тесты: демонстрация связки API + БД.
 *
 * Наследуется от BaseTest:
 * - БД: init() в @BeforeAll, cleanup() в @AfterEach
 * - RestAssured: baseURI из Config.REQRES_BASE_URL в @BeforeEach
 * - API-ключ: из ENV или fallback из Config
 */
public class PlaceholderIntegrationTests extends BasePlaceholderTest {

    /**
     * Smoke-проверка стороннего API (JSONPlaceholder).
     * Демонстрирует базовые проверки статуса и полей.
     */
    @Test
    void getUser_shouldReturnStatusCode200() {
        // Используем URL и эндпоинт из Config
        RestAssured.baseURI = Config.JSON_PLACEHOLDER_BASE_URL;

        RestAssured.given()
                .when()
                // Эндпоинт тоже из Config + динамический ID (если захочешь менять)
                .get(Config.JSON_PLACEHOLDER_USERS_PATH + "/" + Config.EXPECTED_USER_ID)
                .then()
                .statusCode(200)
                .body("name", equalTo(Config.EXPECTED_USER_NAME));
    }

    /**
     * Интеграционный тест: проверка бизнес-логики через SQL.
     * Проверяем агрегацию (COUNT + JOIN) в БД.
     */
    @Test
    void verifyPostsCountViaJoinAndAggregation() throws Exception {
        int postsCount = DatabaseHelper.getPostsCountForUser(Config.EXPECTED_USER_ID);
        assertEquals(2, postsCount, "У пользователя " + Config.EXPECTED_USER_ID + " должно быть ровно 2 поста");
    }

    /**
     * Контрактная проверка (JSON Schema) для стороннего API.
     */
    @Test
    void verifyJsonSchemaForUser() {
        RestAssured.baseURI = Config.JSON_PLACEHOLDER_BASE_URL;
        RestAssured.given()
                .when()
                .get(Config.JSON_PLACEHOLDER_USERS_PATH + "/" + Config.EXPECTED_USER_ID)
                .then()
                .assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/user_response.json"));//берем схему из папки resources
    }
}