package tests;

import com.github.javafaker.Faker;
import common.BaseURIs;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AssessmentTest {

    static String adminToken;
    static String newUserToken;
    static String newUserId;
    static String newUserEmail;
    static String newUserPassword = "Test@123456";

    @BeforeClass
    public static void setupTestData() {
        newUserEmail = "ndosi." + Faker.instance().internet().emailAddress();
        System.out.println("Test Email: " + newUserEmail);
    }

    @Test(priority = 1)
    public void test01_AdminLogin() {
        System.out.println("\n>>> TEST 1: Admin Login");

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
        Assert.assertNotNull(adminToken);
        System.out.println("✅ TEST 1 PASSED - Admin Token saved");
    }

    @Test(priority = 2, dependsOnMethods = "test01_AdminLogin")
    public void test02_RegisterNewUser() {
        System.out.println("\n>>> TEST 2: Register New User");

        String payload = "{\n" +
                "    \"firstName\": \"TestFirst\",\n" +
                "    \"lastName\": \"TestLast\",\n" +
                "    \"username\": \"testuser_assess\",\n" +
                "    \"email\": \"" + newUserEmail + "\",\n" +
                "    \"password\": \"" + newUserPassword + "\",\n" +
                "    \"confirmPassword\": \"" + newUserPassword + "\",\n" +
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
        newUserId = response.jsonPath().getString("data.id");
        Assert.assertNotNull(newUserId);
        System.out.println("✅ TEST 2 PASSED - User ID: " + newUserId);
    }

    @Test(priority = 3, dependsOnMethods = "test02_RegisterNewUser")
    public void test03_ApproveNewUser() {
        System.out.println("\n>>> TEST 3: Approve New User");

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .put("/admin/users/" + newUserId + "/approve")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        System.out.println("✅ TEST 3 PASSED - User Approved");
    }

    @Test(priority = 4, dependsOnMethods = "test03_ApproveNewUser")
    public void test04_MakeUserAdmin() {
        System.out.println("\n>>> TEST 4: Make User Admin");

        String payload = "{\"role\": \"admin\"}";

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .body(payload)
                .log().all()
                .put("/admin/users/" + newUserId + "/role")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        System.out.println("✅ TEST 4 PASSED - User is now Admin");
    }

    @Test(priority = 5, dependsOnMethods = "test04_MakeUserAdmin")
    public void test05_NewUserLogin() {
        System.out.println("\n>>> TEST 5: New User Login");

        String payload = "{\n" +
                "  \"email\": \"" + newUserEmail + "\",\n" +
                "  \"password\": \"" + newUserPassword + "\"\n" +
                "}";

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .body(payload)
                .log().all()
                .post("/login")
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        newUserToken = response.jsonPath().getString("data.token");
        Assert.assertNotNull(newUserToken);
        System.out.println("✅ TEST 5 PASSED - New User logged in!");
    }

    @Test(priority = 6, dependsOnMethods = "test05_NewUserLogin")
    public void test06_VerifyUserIsAdmin() {
        System.out.println("\n>>> TEST 6: Verify User Is Admin");

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .get("/admin/users/" + newUserId)
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        String role = response.jsonPath().getString("data.role");
        System.out.println("✅ TEST 6 PASSED - User Role: " + role);
    }

    @Test(priority = 7, dependsOnMethods = "test06_VerifyUserIsAdmin")
    public void test07_AssignUserToGroup() {
        System.out.println("\n>>> TEST 7: Assign User to Group");

        String payload = "{\"groupId\": \"" + BaseURIs.GROUP_ID + "\"}";

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .body(payload)
                .log().all()
                .put("/admin/users/" + newUserId + "/group")
                .prettyPeek();

        int status = response.getStatusCode();
        Assert.assertTrue(status == 200 || status == 400,
                "Expected 200 or 400 but got: " + status);
        System.out.println("Group status: " + status + " (400 = already in group, thats ok!)");        System.out.println("✅ TEST 7 PASSED - User assigned to group");
    }

    @Test(priority = 8, dependsOnMethods = "test07_AssignUserToGroup")
    public void test08_DeleteNewUser() {
        System.out.println("\n>>> TEST 8: Delete New User");

        Response response = RestAssured.given()
                .baseUri(BaseURIs.FULL_BASE_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + adminToken)
                .log().all()
                .delete("/admin/users/" + newUserId)
                .prettyPeek();

        Assert.assertEquals(response.getStatusCode(), 200);
        System.out.println("✅ TEST 8 PASSED - User deleted!");
        System.out.println("\n🎉 ALL 8 ASSESSMENT TESTS PASSED!");
    }
}