package com.automation.qa.service;

import com.automation.qa.base.BaseApi;
import com.automation.qa.models.User;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserService extends BaseApi {

    private static final String USERS_ENDPOINT = "/users";
    private static final String USER_BY_ID_ENDPOINT = "/users/{id}";

    public Response getAllUsers() {
        return given()
                .spec(getRequestSpec())
                .when()
                .get(USERS_ENDPOINT);
    }

    public Response getUserById(int id) {
        return given()
                .spec(getRequestSpec())
                .pathParam("id", id)
                .when()
                .get(USER_BY_ID_ENDPOINT);
    }

    public Response createUser(User newUser) {
        return given()
                .spec(getRequestSpec())
                .body(newUser)
                .when()
                .post(USERS_ENDPOINT);
    }

    public Response updateUser(int id, User updatedUser) {
        return given()
                .spec(getRequestSpec())
                .pathParam("id", id)
                .body(updatedUser)
                .when()
                .put(USER_BY_ID_ENDPOINT);
    }

    public Response deleteUser(int id) {
        return given()
                .spec(getRequestSpec())
                .pathParam("id", id)
                .when()
                .delete(USER_BY_ID_ENDPOINT);
    }
}
