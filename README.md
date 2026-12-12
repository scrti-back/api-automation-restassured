# API Test Automation Framework - RestAssured & Java 17

Proyecto de automatización de pruebas funcionales, de contrato y de integración para servicios API RESTful, implementado bajo el patrón de diseño **Service Object Model** con arquitectura modular, reportes visuales e integración continua.

## Tecnologías y Herramientas

* **Lenguaje:** Java 17
* **Framework de Pruebas:** JUnit 5
* **Cliente HTTP / API Testing:** RestAssured
* **Serialización / Deserialización JSON:** Jackson Databind (`@JsonIgnoreProperties`, mapeo de objetos anidados y colecciones)
* **Validación de Contratos:** RestAssured JSON Schema Validator
* **Reportes Visuales:** Allure Reports (`allure-junit5` & `allure-rest-assured`)
* **Gestión de Dependencias:** Maven
* **CI/CD:** GitHub Actions

## Arquitectura del Proyecto

```text
api-automation-restassured/
├── .github/workflows/
│   └── maven.yml                # Pipeline CI/CD para ejecución automática y generación de reportes
├── src/test/
│   ├── java/com/automation/qa/
│   │   ├── base/
│   │   │   └── BaseApi.java     # Configuración centralizada con RequestSpecBuilder y filtros de Allure
│   │   ├── config/
│   │   │   └── ConfigReader.java # Lectura dinámica de propiedades de entorno
│   │   ├── models/
│   │   │   ├── Address.java     # POJO para objetos anidados
│   │   │   └── User.java        # POJO principal mapeado con Jackson
│   │   ├── service/
│   │   │   └── UserService.java # Capa de abstracción de endpoints HTTP (/users)
│   │   └── tests/
│   │       └── UserApiTest.java # Suite CRUD, validación de contratos, SLA de tiempo y casos negativos
│   └── resources/
│       ├── config.properties    # Variables externas (URL base y tiempo máximo de respuesta)
│       └── schemas/
│           └── user-schema.json # Contrato JSON Schema Draft-07
└── pom.xml                      # Dependencias y configuración de plugins (Surefire y Allure)
```

### Descripción de Capas

* **`base/`:** Centraliza la configuración base de las peticiones (`baseUri`, `Content-Type` y adjuntos de auditoría HTTP para reportes) mediante `RequestSpecification`.
* **`config/`:** Gestiona la carga de parámetros externos desde `config.properties` para evitar valores quemados (*hardcoded*).
* **`models/`:** POJOs y DTOs mapeados con Jackson (`User`, `Address`).
* **`service/`:** Capa de abstracción de endpoints HTTP que hereda de `BaseApi` (`UserService`).
* **`tests/`:** Suite de pruebas automatizadas con validaciones de códigos HTTP, tiempos de respuesta (SLA), integridad de datos, contratos JSON y casos negativos (`UserApiTest`).
* **`resources/schemas/`:** Esquemas JSON para validar la estructura y tipos de datos de las respuestas de la API.

## Escenarios de Prueba Cubiertos (`UserApiTest`)

* **`GET /users`:** Validación de código `200 OK`, cabecera `Content-Type`, tiempo de respuesta máximo (SLA) y deserialización de colecciones.
* **`GET /users/1`:** Validación estricta de contrato mediante **JSON Schema** y mapeo de objetos anidados (`Address`).
* **`GET /users` (Hamcrest):** Aserciones directas sobre propiedades específicas del cuerpo JSON.
* **`POST /users`:** Serialización de objetos Java a JSON y validación de creación (`201 Created`).
* **`PUT /users/1`:** Actualización completa de registro existente (`200 OK`).
* **`DELETE /users/1`:** Eliminación de recurso por identificador (`200 OK`).
* **`GET /users/9999`:** Caso negativo para validar respuesta ante recursos inexistentes (`404 Not Found`).

## Ejecución de Pruebas y Reportes

### Ejecutar la suite completa
```bash
mvn clean test
```

### Generar y visualizar el reporte interactivo de Allure
```bash
mvn allure:serve
```

## Integración Continua (CI/CD)

Cada `push` o `pull_request` hacia la rama `main` dispara automáticamente el flujo **API Automation CI** en **GitHub Actions**, ejecutando las pruebas en un entorno Ubuntu con JDK 17 y publicando el reporte de Allure como artefacto descargable.

