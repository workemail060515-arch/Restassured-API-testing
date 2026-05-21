package basic;

import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UserRegistration {

    static String authToken;
    static String userID;
    static String registeredEmail;
    static String baseURL = "https://ndosiautomation.co.za";

    @Test(priority = 1)
    public void adminLoginTest() {
        String apiPath = "/APIDEV/login/";
        String payload = "{\n" +
                "  \"email\": \"admin@gmail.com\",\n" +
                "  \"password\": \"@12345678\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(baseURL)
                .basePath(apiPath)
                .header("Content-Type", "application/json")
                .body(payload)
                .log().all()
                .post().prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        authToken = response.jsonPath().getString("data.token");
        System.out.println(" Admin Login PASSED - Token: " + authToken);
    }

    @Test(priority = 2, dependsOnMethods = "adminLoginTest")
    public void registerUser() {
        String apiPath = "/APIDEV/register/";
        registeredEmail = "ndosi." + Faker.instance().internet().emailAddress();

        String payload = "{\n" +
                "    \"firstName\": \"Bethree\",\n" +
                "    \"lastName\": \"Bey\",\n" +
                "    \"username\": \"testuser04\",\n" +
                "    \"email\": \"" + registeredEmail + "\",\n" +
                "    \"password\": \"Test@123456\",\n" +
                "    \"confirmPassword\": \"Test@123456\",\n" +
                "    \"groupId\": \"c1ce77c4-bd1a-42ae-901f-fc3e534c55b8\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(baseURL)
                .basePath(apiPath)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken)
                .body(payload)
                .log().all()
                .post().prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 201);
        userID = response.jsonPath().getString("data.id");
        System.out.println(" Register PASSED - ID: " + userID);
    }

    @Test(priority = 3, dependsOnMethods = "registerUser")
    public void approveUserTest() {
        Response response = RestAssured.given()
                .baseUri(baseURL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + authToken)
                .log().all()
                .put("/APIDEV/admin/users/" + userID + "/approve")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        System.out.println("Approve PASSED");
    }

    @Test(priority = 4, dependsOnMethods = "approveUserTest")
    public void userLoginTest() {
        String apiPath = "/APIDEV/login/";
        String payload = "{\n" +
                "  \"email\": \"" + registeredEmail + "\",\n" +
                "  \"password\": \"Test@123456\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(baseURL)
                .basePath(apiPath)
                .header("Content-Type", "application/json")
                .body(payload)
                .log().all()
                .post().prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        System.out.println("User Login PASSED");
    }
}