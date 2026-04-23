package Bookstore;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class Bookstoretest {

    @BeforeClass
    public void setup() {
        RestAssured.useRelaxedHTTPSValidation();
        RestAssured.baseURI = "https://bookstore.toolsqa.com";
    }

    @Test
    public void checkBooksList() {
        Response apiResponse = given()
                .header("accept", "application/json")
                .when()
                .get("/BookStore/v1/Books")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(apiResponse.getStatusCode(), 200, "Status code must be 200");

        String bookAuthor = apiResponse.jsonPath().getString("books[0].author");
        String bookPublisher = apiResponse.jsonPath().getString("books[0].publisher");

        Assert.assertNotNull(bookAuthor, "Author is null");
        Assert.assertNotNull(bookPublisher, "Publisher is null");
    }

    @Test
    public void createUserTest() {
        String uniqueUser = "TestUser_" + System.currentTimeMillis();

        JSONObject jsonBody = new JSONObject();
        jsonBody.put("userName", uniqueUser)
                .put("password", "Toto123!");

        Response apiResponse = given()
                .contentType("application/json")
                .body(jsonBody.toString())
                .when()
                .post("/Account/v1/User")
                .then()
                .extract().response();

        Assert.assertEquals(apiResponse.getStatusCode(), 201, "Status code must be 201");
        Assert.assertTrue(apiResponse.getBody().asString().contains("userID"),
                "ResponseBody does not contain userID");
    }

    @Test
    public void invalidPasswordTest() {
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("userName", "TOTO")
                .put("password", "Par123!");

        Response apiResponse = given()
                .contentType("application/json")
                .body(jsonBody.toString())
                .when()
                .post("/Account/v1/User")
                .then()
                .extract().response();

        int responseCode = apiResponse.getStatusCode();
        System.out.println("Status Code: " + responseCode);

        String expectedMessage =
                "Passwords must have at least one non alphanumeric character, one digit ('0'-'9'), one uppercase ('A'-'Z'), one lowercase ('a'-'z'), one special character and Password must be eight characters or longer.";

        Assert.assertEquals(apiResponse.getStatusCode(), 400, "Status code must be 400");

        Assert.assertEquals(apiResponse.jsonPath().getString("message"),
                expectedMessage,
                "Error message is incorrect");
    }
}
