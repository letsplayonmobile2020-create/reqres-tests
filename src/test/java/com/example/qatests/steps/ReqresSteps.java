package com.example.qatests.steps;

import com.example.qatests.dtos.LoginRequest;
import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.endpoints.ReqresEndpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class ReqresSteps {

    private final String apiKey;

    public ReqresSteps(String apiKey) {
        this.apiKey = apiKey;
    }

    @Step("Запрос списка пользователей: page={page}")
    public Response requestUsersPage(int page) {
        return given()
                .header("x-api-key", apiKey)
                .queryParam("page", page)
                .when()
                .get(ReqresEndpoints.USERS);
    }

    @Step("Регистрация пользователя: email={email}, password={password}")
    public Response registerUser(String email, String password) {
        var payload = new RegisterRequest(email, password);
        return given()
                .header("x-api-key", apiKey)
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.REGISTER);
    }

    @Step("Логин пользователя: email={email}, password={password}")
    public Response loginUser(String email, String password) {
        var payload = new LoginRequest(email, password);
        return given()
                .header("x-api-key", apiKey)
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.LOGIN);
    }

    @Step("Регистрация без авторизации: email={email}, password={password}")
    public Response registerUserWithoutAuth(String email, String password) {
        var payload = new RegisterRequest(email, password);
        return given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.REGISTER);
    }

    @Step("Логин без авторизации: email={email}, password={password}")
    public Response loginUserWithoutAuth(String email, String password) {
        var payload = new LoginRequest(email, password);
        return given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.LOGIN);
    }
}
