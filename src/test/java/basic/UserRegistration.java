package basic;

import com.github.javafaker.Faker;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class UserRegistration{

    static String authToken;

    static String userID;

    static String baseURL = "https://ndosiautomation.co.za";

    @Test
    public void adminLoginTest() {


        //String baseURL = "https://ndosiautomation.co.za";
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

        int actualStatusCode = response.getStatusCode();
        Assert.assertEquals(actualStatusCode, 200, "Status code should be 200");
        authToken = response.jsonPath().getString("data.token");
        //System.out.println(" Token is: " + authToken);


    }

    @Test(priority = 2)
    public void registerUser(){

        String apiPath = "/APIDEV/register/";
        String registeredEmail = Faker.instance().internet().emailAddress();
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

        int actualStatusCode = response.getStatusCode();
        Assert.assertEquals(actualStatusCode, 201, "Status code should be 201");
        userID = response.jsonPath().getString("data.id");
        System.out.println("Register User ID: " + userID);

    }
}
