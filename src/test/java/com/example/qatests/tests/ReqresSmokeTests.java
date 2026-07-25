package com.example.qatests.tests;

import com.example.qatests.dtos.LoginRequest;
import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.utils.RetryHelper;
import com.example.qatests.utils.TestData;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;


public class ReqresSmokeTests extends BaseReqresTest {

    @Test
    void smoke_usersPagination_withAuth_shouldReturn200() {
        skipIfAuthTestsDisabled();
        steps.requestUsersPage(2)
                .then()
                .statusCode(200)
                .body("page", equalTo(2))
                .body("per_page", equalTo(6))
                .body("data.size()", equalTo(6));
    }

    @Test
    void smoke_usersPagination_shouldReturn200() {
        skipIfAuthTestsDisabled();
        Response response = RetryHelper.executeWithRetry(() -> steps.requestUsersPage(2));
        response.then()
                .statusCode(200)
                .body("page", equalTo(2));
    }

    @Test
    void regression_registerUser_positive() {
        skipIfAuthTestsDisabled();
        // Используем DTO, но данные берем из TestData
        var payload = new RegisterRequest(TestData.EMAIL, "pistol");
        steps.registerUser(TestData.EMAIL, "pistol")
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    void regression_loginUser_positive() {
        skipIfAuthTestsDisabled();
        // Используем DTO, но данные берем из TestData
        var payload = new LoginRequest(TestData.EMAIL, TestData.PASSWORD);
        steps.loginUser(TestData.EMAIL, TestData.PASSWORD)
                .then()
                .statusCode(200)
                .body("token", notNullValue());
    }

    @Test
    void regression_registerUser_withoutAuth_shouldReturn401() {
        steps.registerUserWithoutAuth(TestData.EMAIL, "pistol")
                .then()
                .statusCode(401)
                .body("error", equalTo("missing_api_key"));
    }

    @Test
    void regression_loginUser_withoutAuth_shouldReturn401() {
        steps.loginUserWithoutAuth(TestData.EMAIL, TestData.PASSWORD)
                .then()
                .statusCode(401)
                .body("error", equalTo("missing_api_key"));
    }
}