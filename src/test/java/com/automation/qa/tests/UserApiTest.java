package com.automation.qa.tests;

import com.automation.qa.config.ConfigReader;
import com.automation.qa.models.Address;
import com.automation.qa.models.User;
import com.automation.qa.service.UserService;
import io.qameta.allure.*;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.jupiter.api.Assertions.*;

@Epic("API Testing - JSONPlaceholder")
@Feature("Gestión de Usuarios (/users)")
public class UserApiTest {

    private UserService userService;
    private long maxResponseTime;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        maxResponseTime = ConfigReader.getLongProperty("max.response.time.ms");
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("GET /users - Debe retornar lista de 10 usuarios, código 200 y cumplir SLA de tiempo")
    void testGetAllUsers() {
        Response response = userService.getAllUsers();

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(maxResponseTime));

        List<User> users = response.jsonPath().getList("", User.class);

        assertFalse(users.isEmpty(), "La lista de usuarios no debe estar vacía");
        assertEquals(10, users.size(), "Deben existir exactamente 10 usuarios");
        assertNotNull(users.get(0).getAddress().getCity(), "La ciudad no debe ser nula");
    }

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("GET /users/1 - Debe validar contrato JSON Schema y deserializar dirección anidada")
    void testGetUserByIdAndSchema() {
        Response response = userService.getUserById(1);

        response.then()
                .statusCode(200)
                .time(lessThan(maxResponseTime))
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));

        User user = response.as(User.class);

        assertEquals(1, user.getId());
        assertEquals("Leanne Graham", user.getName());
        assertEquals("Gwenborough", user.getAddress().getCity());
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("POST /users - Debe serializar nuevo usuario y retornar 201 Created")
    void testCreateUser() {
        Address address = new Address("Av. Carlos Izaguirre 450", "Los Olivos", "15301");
        User newUser = new User("Jose Alcantara", "jalcantara", "jose@qa.com", address);

        Response response = userService.createUser(newUser);

        assertEquals(201, response.getStatusCode());

        User createdUser = response.as(User.class);
        assertNotNull(createdUser.getId());
        assertEquals("Jose Alcantara", createdUser.getName());
        assertEquals("Los Olivos", createdUser.getAddress().getCity());
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("PUT /users/1 - Debe actualizar datos de usuario existente y retornar 200")
    void testUpdateUser() {
        Address updatedAddress = new Address("Jr. Unión 123", "Lima", "15001");
        User updatedUser = new User("Jose Actualizado", "jupdated", "updated@qa.com", updatedAddress);

        Response response = userService.updateUser(1, updatedUser);

        assertEquals(200, response.getStatusCode());

        User result = response.as(User.class);
        assertEquals(1, result.getId());
        assertEquals("Jose Actualizado", result.getName());
        assertEquals("Lima", result.getAddress().getCity());
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("DELETE /users/1 - Debe eliminar usuario y retornar 200")
    void testDeleteUser() {
        Response response = userService.deleteUser(1);

        assertEquals(200, response.getStatusCode());
    }

    @Test
    @Severity(SeverityLevel.MINOR)
    @DisplayName("GET /users/9999 - Caso negativo: Debe retornar 404 Not Found")
    void testGetNonExistentUser() {
        Response response = userService.getUserById(9999);

        assertEquals(404, response.getStatusCode());
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("GET /users - Validación directa del JSON con Hamcrest")
    void testGetUsersConHamcrest() {
        userService.getAllUsers()
                .then()
                .statusCode(200)
                .body("[0].name", equalTo("Leanne Graham"))
                .body("[0].address.city", equalTo("Gwenborough"));
    }
}
