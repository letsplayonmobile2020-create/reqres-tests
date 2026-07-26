package com.example.qatests.tests;

import com.example.qatests.config.Config;
import com.example.qatests.utils.DatabaseHelper;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Интеграционные тесты: демонстрация связки API + БД.
 * Все тесты снабжены Allure‑шагами для понятного отчёта.
 */
public class PlaceholderIntegrationTests extends BasePlaceholderTest {

    /**
     * Smoke‑проверка стороннего API (JSONPlaceholder).
     * Демонстрирует базовые проверки статуса и полей.
     */
    @Test
    void getUser_shouldReturnStatusCode200() {
        Response response = Allure.step("Отправляем GET‑запрос для получения пользователя по ID", () -> {
            return steps.getUserById(Config.EXPECTED_USER_ID);
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что в ответе имя пользователя соответствует ожидаемому", () -> {
            steps.assertUserName(response, Config.EXPECTED_USER_NAME);
        });
    }

    /**
     * Интеграционный тест: проверка бизнес‑логики через SQL.
     * Проверяем агрегацию (COUNT + JOIN) в БД.
     */
    @Test
    void verifyPostsCountViaJoinAndAggregation() throws Exception {
        Allure.step("Выполняем SQL‑запрос для получения количества постов пользователя", () -> {
            int postsCount = DatabaseHelper.getPostsCountForUser(Config.EXPECTED_USER_ID);
            assertEquals(2, postsCount, "У пользователя " + Config.EXPECTED_USER_ID + " должно быть ровно 2 поста");
        });
    }

    /**
     * Контрактная проверка (JSON Schema) для стороннего API.
     */
    @Test
    void verifyJsonSchemaForUser() {
        Response response = Allure.step("Отправляем GET‑запрос для получения пользователя по ID", () -> {
            return steps.getUserById(Config.EXPECTED_USER_ID);
        });

        Allure.step("Проверяем, что ответ соответствует JSON‑схеме", () -> {
            steps.assertJsonSchema(response, "schemas/user_response.json");
        });
    }
}
