package com.automation.qa.tests;

import com.automation.qa.models.Address;
import com.automation.qa.models.User;
import com.automation.qa.service.UserService;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

public class UserApiTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    @DisplayName("GET /users - Debe retornar lista de 10 usuarios y código 200")
    void testGetAllUsers() {
        Response response = userService.getAllUsers();

        // 1. Validar código de estado HTTP
        assertEquals(200, response.getStatusCode());

        // 2. Deserializar arreglo JSON a objeto Java List<User> (convertir de JSON a List<User>) usando Jackson por debajo.
        List<User> users = response.jsonPath().getList("", User.class);

        assertFalse(users.isEmpty(), "La lista de usuarios no debe estar vacía");
        assertEquals(10, users.size(), "Deben existir 10 usuarios");
        assertNotNull(users.get(0).getAddress().getCity());
    }

    @Test
    @DisplayName("GET /users/1 - Debe deserializar usuario y su dirección anidada")
    void testGetUserById() {
        Response response = userService.getUserById(1);

        assertEquals(200, response.getStatusCode());

        // Deserializar respuesta JSON a objeto Java User
        User user = response.as(User.class);

        assertEquals(1, user.getId());
        assertEquals("Leanne Graham", user.getName());
        assertEquals("Gwenborough", user.getAddress().getCity());
    }

    @Test
    @DisplayName("POST /users - Debe serializar nuevo usuario y retornar 201 Created")
    void testCreateUser() {
        Address address = new Address("Av. Carlos Izaguirre 450", "Los Olivos", "15301");
        User newUser = new User("Jose Alcantara", "jalcantara", "jose@qa.com", address);

        Response response = userService.createUser(newUser);

        assertEquals(201, response.getStatusCode());

        // Deserializar respuesta JSON a objeto Java User
        User createdUser = response.as(User.class);
        assertNotNull(createdUser.getId());
        assertEquals("Jose Alcantara", createdUser.getName());
        assertEquals("Los Olivos", createdUser.getAddress().getCity());
    }

    @Test
    @DisplayName("GET /users/9999 - Caso negativo: Debe retornar 404 Not Found")
    void testGetNonExistentUser() {
        Response response = userService.getUserById(9999);

        assertEquals(404, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /users - Validación directa del JSON con Hamcrest (.then().body())")
    void testGetUsersConHamcrest() {
        userService.getAllUsers()
                .then()
                .statusCode(200)
                .body("[0].name", equalTo("Leanne Graham"))
                .body("[0].address.city", equalTo("Gwenborough"));
    }
}
