package tests;

import common.BaseURIs;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NegativeTests {

    @Test
    public void testLoginWithWrongPassword() {
        System.out.println("\n>>> NEGATIVE TEST 1: Wrong Password");

        String payload = "{\n" +
                "  \"email\": \"admin@gmail.com\",\n" +
                "  \"password\": \"WrongPassword999\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .body(payload)
                .log().all()
                .post("/login")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 401);
        System.out.println("✅ Wrong Password - Got 401 as expected!");
    }

    @Test
    public void testAccessProfileWithoutToken() {
        System.out.println("\n>>> NEGATIVE TEST 2: No Token");

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .log().all()
                .get("/profile")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 401);
        System.out.println("✅ No Token - Got 401 as expected!");
    }
}