package com.automation.qa.service;

import com.automation.qa.models.User;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class UserService {

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    public Response getAllUsers() {
        return given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .when()
                .get("/users");
    }

    public Response getUserById(int id) {
        return given()
                .baseUri(BASE_URL)
                .pathParam("id", id)
                .when()
                .get("/users/{id}");
    }

    public Response createUser(User newUser) {
        return given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(newUser) // Jackson serializa (convierte) el objeto Java a JSON aquí
                .when()
                .post("/users");
    }

    public Response deleteUser(int id) {
        return given()
                .baseUri(BASE_URL)
                .pathParam("id", id)
                .when()
                .delete("/users/{id}");
    }

}

/*
Response response = given()
        .when()
        .get("/api/usuarios/1");

// 1. STATUS
int status = response.getStatusCode();

// 2. HEADERS (Aquí están todos los encabezados)
String contentType = response.getHeader("Content-Type"); // Un header específico
Headers todosLosHeaders = response.getHeaders();         // Todos los headers

// 3. BODY (Aquí está el cuerpo completo)
String bodyComoTexto = response.getBody().asString();    // JSON crudo en String
Usuario usuarioObjeto = response.getBody().as(Usuario.class); // Mapeado a clase Java
* */
