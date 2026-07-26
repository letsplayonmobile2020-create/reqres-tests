package com.example.qatests.tests;

import com.example.qatests.dtos.LoginRequest;
import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.utils.RetryHelper;
import com.example.qatests.utils.TestData;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ReqresSmokeTests extends BaseReqresTest {

    @Test
    void smoke_usersPagination_withAuth_shouldReturn200() {
        skipIfAuthTestsDisabled();

        Allure.step(
                "Проверка пагинации пользователей (страница 2) с авторизацией: ожидаем статус 200, page=2, per_page=6, data содержит 6 записей",
                () -> {
                    steps.requestUsersPage(2)
                            .then()
                            .statusCode(200)
                            .body("page", equalTo(2))
                            .body("per_page", equalTo(6))
                            .body("data.size()", equalTo(6));
                }
        );
    }

    @Test
    void smoke_usersPagination_shouldReturn200() {
        skipIfAuthTestsDisabled();

        Allure.step(
                "Запрос списка пользователей (страница 2) с повторной попыткой (Retry): ожидаем статус 200 и корректный page=2",
                () -> {
                    Response response = RetryHelper.executeWithRetry(() -> steps.requestUsersPage(2));
                    response.then()
                            .statusCode(200)
                            .body("page", equalTo(2));
                }
        );
    }

    // ЭТАЛОННЫЙ ТЕСТ: DTO передаётся целиком, RestAssured сериализует record в JSON
    @Test
    void regression_registerUser_positive() {
        skipIfAuthTestsDisabled();

        Allure.step(
                "Позитивная регистрация пользователя через DTO: email=" + TestData.EMAIL + ", пароль='pistol'; ожидаем статус 200 и наличие id в ответе",
                () -> {
                    var payload = new RegisterRequest(TestData.EMAIL, "pistol");

                    // Передаём объект целиком — это и есть смысл DTO
                    steps.registerUser(payload.email(), payload.password())
                            .then()
                            .statusCode(200)
                            .body("id", notNullValue());
                }
        );
    }

    @Test
    void regression_loginUser_positive() {
        skipIfAuthTestsDisabled();

        Allure.step(
                "Позитивный логин пользователя: email=" + TestData.EMAIL + ", пароль из TestData; ожидаем статус 200 и наличие токена",
                () -> {
                    // Для логина тоже можно сделать DTO-метод, но пока оставим как есть
                    steps.loginUser(TestData.EMAIL, TestData.PASSWORD)
                            .then()
                            .statusCode(200)
                            .body("token", notNullValue());
                }
        );
    }

    @Test
    void regression_registerUser_withoutAuth_shouldReturn401() {
        Allure.step(
                "Негативная проверка регистрации без API‑ключа: email=" + TestData.EMAIL + "; ожидаем статус 401 и ошибку 'missing_api_key'",
                () -> {
                    steps.registerUserWithoutAuth(TestData.EMAIL, "pistol")
                            .then()
                            .statusCode(401)
                            .body("error", equalTo("missing_api_key"));
                }
        );
    }

    @Test
    void regression_loginUser_withoutAuth_shouldReturn401() {
        Allure.step(
                "Негативная проверка логина без API‑ключа: email=" + TestData.EMAIL + "; ожидаем статус 401 и ошибку 'missing_api_key'",
                () -> {
                    steps.loginUserWithoutAuth(TestData.EMAIL, TestData.PASSWORD)
                            .then()
                            .statusCode(401)
                            .body("error", equalTo("missing_api_key"));
                }
        );
    }
}
