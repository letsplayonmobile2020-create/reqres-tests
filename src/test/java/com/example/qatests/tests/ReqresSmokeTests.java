package com.example.qatests.tests;

import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.utils.RetryHelper;
import com.example.qatests.utils.TestData;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

/**
 * Набор smoke‑ и regression‑тестов для API Reqres.
 * Тесты используют атомарные шаги Allure для детализации отчёта.
 */
public class ReqresSmokeTests extends BaseReqresTest {

    /**
     * Проверяет пагинацию пользователей (страница 2) с авторизацией.
     * Ожидаемый результат: статус 200, page=2, per_page=6, data содержит 6 записей.
     */
    @Test
    void smoke_usersPagination_withAuth_shouldReturn200() {
        skipIfAuthTestsDisabled();

        Response response = Allure.step("Отправляем запрос пагинации пользователей (page=2) с авторизацией", () -> {
            return steps.requestUsersPage(2);
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что номер страницы равен 2", () -> {
            steps.assertPageNumber(response, 2);
        });

        Allure.step("Проверяем, что per_page равен 6", () -> {
            steps.assertPerPage(response, 6);
        });

        Allure.step("Проверяем, что в data ровно 6 записей", () -> {
            steps.assertDataSize(response, 6);
        });
    }

    /**
     * Проверяет пагинацию пользователей (страница 2) с повторной попыткой (Retry).
     * Ожидаемый результат: статус 200, page=2.
     */
    @Test
    void smoke_usersPagination_shouldReturn200() {
        skipIfAuthTestsDisabled();

        Response response = Allure.step("Выполняем запрос с повторной попыткой (Retry) для страницы 2", () -> {
            return RetryHelper.executeWithRetry(() -> steps.requestUsersPage(2));
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что номер страницы равен 2", () -> {
            steps.assertPageNumber(response, 2);
        });
    }

    /**
     * Проверяет позитивную регистрацию пользователя через DTO.
     * Ожидаемый результат: статус 200, в ответе присутствует id.
     */
    @Test
    void regression_registerUser_positive() {
        skipIfAuthTestsDisabled();

        var payload = new RegisterRequest(TestData.EMAIL, "pistol");

        Response response = Allure.step("Отправляем запрос на регистрацию пользователя", () -> {
            return steps.registerUser(payload.email(), payload.password());
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что в ответе присутствует id пользователя", () -> {
            steps.assertIdPresent(response);
        });
    }

    /**
     * Проверяет позитивный логин пользователя.
     * Ожидаемый результат: статус 200, в ответе присутствует токен.
     */
    @Test
    void regression_loginUser_positive() {
        skipIfAuthTestsDisabled();

        Response response = Allure.step("Отправляем запрос на логин пользователя", () -> {
            return steps.loginUser(TestData.EMAIL, TestData.PASSWORD);
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что в ответе присутствует токен", () -> {
            steps.assertTokenPresent(response);
        });
    }

    /**
     * Проверяет негативную регистрацию без API‑ключа.
     * Ожидаемый результат: статус 401, ошибка 'missing_api_key'.
     */
    @Test
    void regression_registerUser_withoutAuth_shouldReturn401() {
        Response response = Allure.step("Отправляем запрос на регистрацию без API-ключа", () -> {
            return steps.registerUserWithoutAuth(TestData.EMAIL, "pistol");
        });

        Allure.step("Проверяем, что статус ответа равен 401", () -> {
            steps.assertStatusCode(response, 401);
        });

        Allure.step("Проверяем, что в ответе ошибка 'missing_api_key'", () -> {
            steps.assertMissingApiKeyError(response);
        });
    }

    /**
     * Проверяет негативный логин без API‑ключа.
     * Ожидаемый результат: статус 401, ошибка 'missing_api_key'.
     */
    @Test
    void regression_loginUser_withoutAuth_shouldReturn401() {
        Response response = Allure.step("Отправляем запрос на логин без API-ключа", () -> {
            return steps.loginUserWithoutAuth(TestData.EMAIL, TestData.PASSWORD);
        });

        Allure.step("Проверяем, что статус ответа равен 401", () -> {
            steps.assertStatusCode(response, 401);
        });

        Allure.step("Проверяем, что в ответе ошибка 'missing_api_key'", () -> {
            steps.assertMissingApiKeyError(response);
        });
    }
}