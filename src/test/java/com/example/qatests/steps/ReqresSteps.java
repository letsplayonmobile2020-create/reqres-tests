package com.example.qatests.steps;

import com.example.qatests.dtos.LoginRequest;
import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.endpoints.ReqresEndpoints;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class ReqresSteps {

    private final String apiKey;

    public ReqresSteps(String apiKey) {
        this.apiKey = apiKey;
    }

    public Response requestUsersPage(int page) {
        return given()
                .header("x-api-key", apiKey)
                .queryParam("page", page)
                .when()
                .get(ReqresEndpoints.USERS);
    }

    public Response registerUser(String email, String password) {
        var payload = new RegisterRequest(email, password);
        return given()
                .header("x-api-key", apiKey)
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.REGISTER);
    }

    public Response loginUser(String email, String password) {
        var payload = new LoginRequest(email, password);
        return given()
                .header("x-api-key", apiKey)
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.LOGIN);
    }

    public Response registerUserWithoutAuth(String email, String password) {
        var payload = new RegisterRequest(email, password);
        return given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.REGISTER);
    }

    public Response loginUserWithoutAuth(String email, String password) {
        var payload = new LoginRequest(email, password);
        return given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ReqresEndpoints.LOGIN);
    }
}
