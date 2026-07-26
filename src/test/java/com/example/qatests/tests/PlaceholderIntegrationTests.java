package com.example.qatests.tests;

import com.example.qatests.config.Config;
import com.example.qatests.utils.DatabaseHelper;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Интеграционные тесты: демонстрация связки API + БД.
 * Все тесты снабжены Allure-шагами для понятного отчёта.
 */
public class PlaceholderIntegrationTests extends BasePlaceholderTest {

    /**
     * Smoke-проверка стороннего API (JSONPlaceholder).
     * Демонстрирует базовые проверки статуса и полей.
     */
    @Test
    void getUser_shouldReturnStatusCode200() {
        Allure.step(
                "Smoke-проверка пользователя через JSONPlaceholder: ожидаем статус 200 и имя " + Config.EXPECTED_USER_NAME,
                () -> {
                    RestAssured.baseURI = Config.JSON_PLACEHOLDER_BASE_URL;

                    RestAssured.given()
                            .when()
                            .get(Config.JSON_PLACEHOLDER_USERS_PATH + "/" + Config.EXPECTED_USER_ID)
                            .then()
                            .statusCode(200)
                            .body("name", equalTo(Config.EXPECTED_USER_NAME));
                }
        );
    }

    /**
     * Интеграционный тест: проверка бизнес-логики через SQL.
     * Проверяем агрегацию (COUNT + JOIN) в БД.
     */
    @Test
    void verifyPostsCountViaJoinAndAggregation() throws Exception {
        Allure.step(
                "Интеграционная проверка количества постов пользователя через SQL: ожидаем ровно 2 поста для пользователя " + Config.EXPECTED_USER_ID,
                () -> {
                    int postsCount = DatabaseHelper.getPostsCountForUser(Config.EXPECTED_USER_ID);
                    assertEquals(2, postsCount, "У пользователя " + Config.EXPECTED_USER_ID + " должно быть ровно 2 поста");
                }
        );
    }

    /**
     * Контрактная проверка (JSON Schema) для стороннего API.
     */
    @Test
    void verifyJsonSchemaForUser() {
        Allure.step(
                "Контрактная проверка ответа пользователя по JSON-схеме: ожидаем соответствие схеме schemas/user_response.json",
                () -> {
                    RestAssured.baseURI = Config.JSON_PLACEHOLDER_BASE_URL;
                    RestAssured.given()
                            .when()
                            .get(Config.JSON_PLACEHOLDER_USERS_PATH + "/" + Config.EXPECTED_USER_ID)
                            .then()
                            .assertThat()
                            .body(matchesJsonSchemaInClasspath("schemas/user_response.json"));
                }
        );
    }
}
