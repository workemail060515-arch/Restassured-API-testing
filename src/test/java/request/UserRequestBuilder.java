package request;

import common.BaseURIs;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class UserRequestBuilder {

    public static Response loginUser(String email, String password) {
        String payload = "{\n" +
                "  \"email\": \"" + email + "\",\n" +
                "  \"password\": \"" + password + "\"\n" +
                "}";

        return RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .body(payload)
                .log().all()
                .post("/login")
                .prettyPeek();
    }

    public static Response registerUser(String token, String email,
                                        String password, String groupId) {
        String payload = "{\n" +
                "    \"firstName\": \"TestFirst\",\n" +
                "    \"lastName\": \"TestLast\",\n" +
                "    \"username\": \"testuser_assess\",\n" +
                "    \"email\": \"" + email + "\",\n" +
                "    \"password\": \"" + password + "\",\n" +
                "    \"confirmPassword\": \"" + password + "\",\n" +
                "    \"groupId\": \"" + groupId + "\"\n" +
                "}";

        return RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .body(payload)
                .log().all()
                .post("/register")
                .prettyPeek();
    }

    public static Response getUserProfile(String token) {
        return RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .log().all()
                .get("/profile")
                .prettyPeek();
    }
}