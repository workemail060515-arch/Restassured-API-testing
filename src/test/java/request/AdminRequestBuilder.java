package request;

import common.BaseURIs;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class AdminRequestBuilder {

    public static Response adminLogin() {
        return UserRequestBuilder.loginUser(
                BaseURIs.ADMIN_EMAIL,
                BaseURIs.ADMIN_PASSWORD
        );
    }

    public static Response approveUser(String adminToken, String userId) {
        return RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .put("/admin/users/" + userId + "/approve")
                .prettyPeek();
    }

    public static Response deleteUser(String adminToken, String userId) {
        return RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .delete("/admin/users/" + userId)
                .prettyPeek();
    }

    public static Response getUserById(String adminToken, String userId) {
        return RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .get("/admin/users/" + userId)
                .prettyPeek();
    }
}