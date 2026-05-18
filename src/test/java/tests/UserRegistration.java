package tests;

import com.github.javafaker.Faker;
import common.BaseURIs;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UserRegistration {

    static String adminToken;
    static String userId;

    @Test(priority = 1)
    public void adminLoginTest() {
        System.out.println("\n>>> Admin Login");

        String payload = "{\n" +
                "  \"email\": \"admin@gmail.com\",\n" +
                "  \"password\": \"@12345678\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .body(payload)
                .log().all()
                .post("/login")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        adminToken = response.jsonPath().getString("data.token");
        System.out.println("✅ Admin Login PASSED");
    }

    @Test(priority = 2, dependsOnMethods = "adminLoginTest")
    public void registerUserTest() {
        System.out.println("\n>>> Register User");

        String email = "ndosi." + Faker.instance().internet().emailAddress();

        String payload = "{\n" +
                "    \"firstName\": \"Bethree\",\n" +
                "    \"lastName\": \"Bey\",\n" +
                "    \"username\": \"testuser04\",\n" +
                "    \"email\": \"" + email + "\",\n" +
                "    \"password\": \"Test@123456\",\n" +
                "    \"confirmPassword\": \"Test@123456\",\n" +
                "    \"groupId\": \"" + BaseURIs.GROUP_ID + "\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .body(payload)
                .log().all()
                .post("/register")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 201);
        userId = response.jsonPath().getString("data.id");
        System.out.println("✅ Register PASSED - ID: " + userId);
    }
}