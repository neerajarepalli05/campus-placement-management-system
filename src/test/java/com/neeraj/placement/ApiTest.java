package com.neeraj.placement;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.util.Map;
import static io.restassured.RestAssured.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiTest {
    @LocalServerPort int port;

    @Test
    void drivesNeedLogin() {
        given().port(port).when().get("/api/drives").then().statusCode(401);
    }

    @Test
    void studentCannotCreateDrive() {
        String token = given().port(port).contentType(ContentType.JSON)
                .body(Map.of("email", "student@demo.com", "password", "test-student-pass"))
                .when().post("/api/auth/login")
                .then().statusCode(200).extract().path("token");

        given().port(port).auth().oauth2(token).contentType(ContentType.JSON).body("{}")
                .when().post("/api/drives").then().statusCode(403);
    }
}
