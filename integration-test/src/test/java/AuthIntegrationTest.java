import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class AuthIntegrationTest {
    @BeforeAll
    static void setUp(){
        RestAssured.baseURI = "http://localhost:4004";
    }
    @Test
    void shouldReturnOkforLogin(){
        // Arrange
        String payLoad = """
                    {
                        "email" : "testuser@test.com",
                        "password" : "password123"
                    }
                """;
        // Act and Assert
        Response response = given()
                .contentType("application/json")
                .body(payLoad)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .body("token",notNullValue())
                .extract()
                .response();
        String token = response.path("token");
        System.out.println("Generated Token : "+token);
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asPrettyString());
    }
    @Test
    public void shouldReturnUnauthorizedException(){
        String payLoad = """
                {
                    "email" : "testuser@test.com",
                    "password" : "password321"
                }
                """;
        given()
                .contentType("application/json")
                .body(payLoad)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401);
        
    }
}
