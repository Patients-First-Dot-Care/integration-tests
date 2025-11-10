import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AuthIntegrationTests {

  @BeforeAll
  static void setUp() {
    RestAssured.baseURI = "http://localhost:4004/api/auth";
  }

  @Test
  public void shouldReturn200WithValidToken() {
    // arrange
    String loginPayload = """
    {
      "email": "testuser@test.com",
      "password": "password123"
    }
    """;

    // act
    Response response = RestAssured
      .given()
      .contentType("application/json")
      .body(loginPayload)
      .when()
      .post("/login")
      // assert
      .then()
      .statusCode(200)
      .body("token", notNullValue())
      .extract()
      .response();

      System.out.println("Token: " + response.jsonPath().getString("token"));
  }

  @Test
  public void shouldReturn400WithMalformedEmail() {
    // arrange
    String loginPayload = """
    {
      "email": "testusertest.com",
      "password": "password123"
    }
    """;

    // act
    RestAssured
      .given()
      .contentType("application/json")
      .body(loginPayload)
      .when()
      .post("/login")
      // assert
      .then()
      .statusCode(400)
      .body("token", nullValue());
  }

  @Test
  public void shouldReturn403WithInvalidPassword() {
    // arrange
    String loginPayload = """
    {
      "email": "testuser@test.com",
      "password": "pasxword124"
    }
    """;

    // act
    RestAssured
      .given()
      .contentType("application/json")
      .body(loginPayload)
      .when()
      .post("/login")
      // assert
      .then()
      .statusCode(403)
      .body("token", nullValue());
  }
  
  @Test
  public void shouldReturn404IfUserDoesNotExist() {
    // arrange
    String loginPayload = """
    {
      "email": "testuserzzx@test.com",
      "password": "password123"
    }
    """;

    // act
    RestAssured
      .given()
      .contentType("application/json")
      .body(loginPayload)
      .when()
      .post("/login")
      // assert
      .then()
      .statusCode(404)
      .body("token", nullValue());
  }
}
