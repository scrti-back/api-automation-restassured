# API Test Automation Framework - RestAssured & Java 17

Proyecto de automatización de pruebas funcionales y de integración para servicios **API RESTful**, implementado bajo el patrón de diseño **Service Object Model**.

## Tecnologías y Herramientas
* **Lenguaje:** Java 17
* **Framework de Pruebas:** JUnit 5
* **Cliente HTTP / API Testing:** RestAssured
* **Serialización / Deserialización JSON:** Jackson Databind (`@JsonIgnoreProperties`, mapeo de objetos anidados y colecciones)
* **Gestión de Dependencias:** Maven

## Arquitectura del Proyecto
* `models/`: POJOs y DTOs mapeados con Jackson (`User`, `Address`).
* `service/`: Capa de abstracción de endpoints HTTP (`UserService`).
* `tests/`: Suite de pruebas automatizadas con validaciones de códigos HTTP, integridad de datos y casos negativos (`UserApiTest`).

## Ejecución de Pruebas
```bash
mvn test
```
