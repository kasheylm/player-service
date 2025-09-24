package com.qa.tests;

import com.qa.tests.dto.Player;
import com.qa.tests.utils.TestDataGenerator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

@Epic("Player Controller API")
@Feature("Player Management")
public class PlayerControllerTest extends BaseTest {

    // Test 1: Positive - Supervisor creates a user
    @Test(priority = 1, description = "Supervisor successfully creates a player with the 'user' role")
    @Story("User Creation")
    @Severity(SeverityLevel.CRITICAL)
    public void supervisorShouldCreateUser() {
        Player newUser = TestDataGenerator.createValidPlayer("user");
        playerClient.createPlayer("supervisor", newUser)
                .then()
                .statusCode(200)
                .body("login", equalTo(newUser.getLogin()));
    }

    // Test 2: Positive - Supervisor creates an admin
    @Test(priority = 1, description = "Supervisor successfully creates a player with the 'admin' role")
    @Story("User Creation")
    @Severity(SeverityLevel.CRITICAL)
    public void supervisorShouldCreateAdmin() {
        Player newUser = TestDataGenerator.createValidPlayer("admin");
        playerClient.createPlayer("supervisor", newUser)
                .then()
                .statusCode(200)
                .body("login", equalTo(newUser.getLogin()));
    }

    // Test 3: Negative - Supervisor cant creates a supervisor
    @Test(priority = 1, description = "Supervisor cant create a player with the 'supervisor' role")
    @Story("User Creation")
    @Severity(SeverityLevel.CRITICAL)
    public void supervisorShouldNotCreateSupervisor() {
        Player newUser = TestDataGenerator.createValidPlayer("supervisor");
        playerClient.createPlayer("supervisor", newUser)
                .then()
                .statusCode(400);
    }

    // Test 4: Positive - Admin creates an admin
    @Test(priority = 1, description = "Admin successfully creates a player with the 'admin' role")
    @Story("User Creation")
    @Severity(SeverityLevel.CRITICAL)
    public void adminShouldCreateAdmin() {
        Player newAdmin = TestDataGenerator.createValidPlayer("admin");
        playerClient.createPlayer("admin", newAdmin)
                .then()
                .statusCode(200)
                .body("login", equalTo(newAdmin.getLogin()));
    }

    // Test 5: Positive - Admin creates a user
    @Test(priority = 1, description = "Admin successfully creates a player with the 'user' role")
    @Story("User Creation")
    @Severity(SeverityLevel.CRITICAL)
    public void adminShouldCreateUser() {
        Player newAdmin = TestDataGenerator.createValidPlayer("user");
        playerClient.createPlayer("admin", newAdmin)
                .then()
                .statusCode(200)
                .body("login", equalTo(newAdmin.getLogin()));
    }

    // Test 6: Negative - Admin cant creates a supervisor
    @Test(priority = 1, description = "Admin cant create a player with the 'supervisor' role")
    @Story("User Creation")
    @Severity(SeverityLevel.CRITICAL)
    public void adminShouldNotCreateSupervisor() {
        Player newAdmin = TestDataGenerator.createValidPlayer("supervisor");
        playerClient.createPlayer("admin", newAdmin)
                .then()
                .statusCode(403);
    }

    // Test 7: Negative - User cannot create another user
    @Test(priority = 2, description = "A 'user' role attempts to create a player and is forbidden")
    @Story("Authorization")
    @Severity(SeverityLevel.NORMAL)
    public void userShouldNotCreatePlayer() {
        // First, create a user to act as the editor
        Player editorUser = TestDataGenerator.createValidPlayer("user");
        String editorLogin = playerClient.createPlayer("supervisor", editorUser).then().extract().path("login");

        Player newUser = TestDataGenerator.createValidPlayer("user");
        playerClient.createPlayer(editorLogin, newUser)
                .then()
                .statusCode(403); // Forbidden
    }

    // Test 8: Negative - Boundary Age Validation
    @Test(dataProvider = "boundaryAges", priority = 2, description = "System rejects player creation with boundary ages (16 and 60)")
    @Story("Validation Rules")
    @Severity(SeverityLevel.NORMAL)
    public void shouldNotCreatePlayerWithBoundaryAge(int age) {
        Player player = TestDataGenerator.createValidPlayer("user");
        player.setAge(age);
        playerClient.createPlayer("admin", player)
                .then()
                .statusCode(403); // Bad Request
    }

    @DataProvider(name = "boundaryAges")
    public Object[][] boundaryAgesProvider() {
        return new Object[][]{{16}, {60}};
    }

    // Test 9: Negative - Duplicate Login
    @Test(priority = 2, description = "System rejects player creation with a duplicate login")
    @Story("Validation Rules")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldNotCreatePlayerWithDuplicateLogin() {
        Player player = TestDataGenerator.createValidPlayer("user");
        playerClient.createPlayer("admin", player).then().statusCode(200);

        Player duplicatePlayer = TestDataGenerator.createValidPlayer("user");
        duplicatePlayer.setLogin(player.getLogin()); // Use the same login
        playerClient.createPlayer("admin", duplicatePlayer)
                .then()
                .statusCode(400);
    }

    // Test 10: Negative - Duplicate ScreenName
    @Test(priority = 2, description = "System rejects player creation with a duplicate screen name")
    @Story("Validation Rules")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldNotCreatePlayerWithDuplicateScreenName() {
        Player player = TestDataGenerator.createValidPlayer("user");
        playerClient.createPlayer("supervisor", player).then().statusCode(200);

        Player duplicatePlayer = TestDataGenerator.createValidPlayer("user");
        duplicatePlayer.setScreenName(player.getScreenName()); // Use the same screenName
        playerClient.createPlayer("supervisor", duplicatePlayer)
                .then()
                .statusCode(400);
    }

    // Test 11: Negative - Invalid Role
    @Test(priority = 2, description = "System rejects player creation with a non-allowed role ('supervisor')")
    @Story("Validation Rules")
    @Severity(SeverityLevel.NORMAL)
    public void shouldNotCreatePlayerWithSupervisorRole() {
        Player player = TestDataGenerator.createValidPlayer("supervisor");
        playerClient.createPlayer("supervisor", player)
                .then()
                .statusCode(400);
    }

    // Test 12: Negative - Invalid Gender
    @Test(priority = 2, description = "System rejects player creation with an invalid gender")
    @Story("Validation Rules")
    @Severity(SeverityLevel.NORMAL)
    public void shouldNotCreatePlayerWithInvalidGender() {
        Player player = TestDataGenerator.createValidPlayer("user");
        player.setGender("other");
        playerClient.createPlayer("admin", player)
                .then()
                .statusCode(403);
    }

    // Test 13: Negative - Password too short
    @Test(priority = 2, description = "System rejects player creation with a password below the minimum length")
    @Story("Validation Rules")
    @Severity(SeverityLevel.NORMAL)
    public void shouldNotCreatePlayerWithShortPassword() {
        Player player = TestDataGenerator.createValidPlayer("user");
        player.setPassword("short"); // 5 chars
        playerClient.createPlayer("admin", player)
                .then()
                .statusCode(403);
    }

    // Test 14: Negative - Missing required field (Login)
    @Test(priority = 2, description = "System rejects player creation with a missing required field (login)")
    @Story("Validation Rules")
    @Severity(SeverityLevel.NORMAL)
    public void shouldNotCreatePlayerWithMissingLogin() {
        Player player = TestDataGenerator.createValidPlayer("user");
        player.setLogin(null);
        playerClient.createPlayer("admin", player)
                .then()
                .statusCode(403);
    }

    // Test 15: Positive - Get Player by ID
    @Test(priority = 2, description = "Successfully retrieve a created player's details by their ID")
    @Story("Data Retrieval")
    @Severity(SeverityLevel.CRITICAL)
    public void shouldGetPlayerById() {
        Player player = TestDataGenerator.createValidPlayer("user");
        int playerId = playerClient.createPlayer("admin", player)
                .then().statusCode(200).extract().path("id");
        
        playerClient.getPlayerById(playerId)
                .then()
                .statusCode(200)
                .body("id", equalTo(playerId))
                .body("login", equalTo(player.getLogin()));
    }

    // Test 16: Positive - Supervisor updates a user
    @Test(priority = 3, description = "Supervisor successfully updates the age and screen name of a user")
    @Story("User Modification")
    @Severity(SeverityLevel.CRITICAL)
    public void supervisorShouldUpdateUser() {
        Player player = TestDataGenerator.createValidPlayer("user");
        int playerId = playerClient.createPlayer("supervisor", player)
                .then().statusCode(200).extract().path("id");

        Player updateRequest = new Player();
        updateRequest.setAge(35);
        updateRequest.setScreenName("UpdatedScreenName" + System.currentTimeMillis());

        playerClient.updatePlayer("supervisor", playerId, updateRequest)
                .then()
                .statusCode(200)
                .body("age", equalTo(35))
                .body("screenName", equalTo(updateRequest.getScreenName()));
    }

    // Test 17: Positive - Admin updates their own password
    @Test(priority = 3, description = "Admin successfully updates their own password")
    @Story("User Modification")
    @Severity(SeverityLevel.NORMAL)
    public void adminShouldUpdateSelf() {
        Player newAdmin = TestDataGenerator.createValidPlayer("admin");
        Response createResponse = playerClient.createPlayer("supervisor", newAdmin).then().extract().response();
        int newAdminId = createResponse.path("id");
        String newAdminLogin = createResponse.path("login");

        Player updateRequest = new Player();
        updateRequest.setPassword("newValidPassword123");

        playerClient.updatePlayer(newAdminLogin, newAdminId, updateRequest)
                .then()
                .statusCode(200);
    }
    
    // Test 18: Positive - User updates their own screen name
    @Test(priority = 3, description = "A user successfully updates their own screen name")
    @Story("User Modification")
    @Severity(SeverityLevel.NORMAL)
    public void userShouldUpdateSelf() {
        Player user = TestDataGenerator.createValidPlayer("user");
        Response createResponse = playerClient.createPlayer("supervisor", user).then().extract().response();
        int userId = createResponse.path("id");
        String userLogin = createResponse.path("login");

        Player updateRequest = new Player();
        updateRequest.setScreenName("userNewScreenName" + System.currentTimeMillis());

        playerClient.updatePlayer(userLogin, userId, updateRequest)
                .then()
                .statusCode(200)
                .body("screenName", equalTo(updateRequest.getScreenName()));
    }

    // Test 19: Negative - Admin cannot update Supervisor
    @Test(priority = 3, description = "An admin's attempt to update the supervisor is forbidden")
    @Story("Authorization")
    @Severity(SeverityLevel.CRITICAL)
    public void adminShouldNotUpdateSupervisor() {
        int supervisorId = 1; // Assuming supervisor ID is 1 from requirements
        Player updateRequest = new Player();
        updateRequest.setAge(50);
        playerClient.updatePlayer("admin", supervisorId, updateRequest)
                .then()
                .statusCode(403);
    }
    
    // Test 20: Positive - Admin deletes a user
    @Test(priority = 4, description = "Admin successfully deletes a user, who then cannot be retrieved")
    @Story("User Deletion")
    @Severity(SeverityLevel.CRITICAL)
    public void adminShouldDeleteUser() {
        Player player = TestDataGenerator.createValidPlayer("user");
        int playerId = playerClient.createPlayer("admin", player)
                .then().statusCode(200).extract().path("id");

        playerClient.deletePlayer("admin", playerId)
                .then()
                .statusCode(204);

        playerClient.getPlayerById(playerId)
                .then()
                .statusCode(404); // Not Found
    }

    // Test 21: Negative (Critical Bug Check) - Cannot delete Supervisor
    @Test(priority = 4, description = "Attempt to delete the supervisor user is forbidden")
    @Story("Authorization")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldNotDeleteSupervisor() {
        int supervisorId = 1; // From requirements, supervisor is pre-created
        playerClient.deletePlayer("admin", supervisorId)
                .then()
                .statusCode(403);
    }

    // Test 22: Negative - User cannot delete themselves
    @Test(priority = 4, description = "A user's attempt to delete themselves is forbidden")
    @Story("Authorization")
    @Severity(SeverityLevel.NORMAL)
    public void userShouldNotDeleteSelf() {
        Player user = TestDataGenerator.createValidPlayer("user");
        Response createResponse = playerClient.createPlayer("supervisor", user).then().extract().response();
        int userId = createResponse.path("id");
        String userLogin = createResponse.path("login");

        playerClient.deletePlayer(userLogin, userId)
                .then()
                .statusCode(403);
    }

    // Test 23: Full Scenario Test
    @Test(priority = 5, description = "End-to-end scenario: Supervisor > creates admin > who creates user > who is updated and then deleted")
    @Story("End-to-End Scenarios")
    @Severity(SeverityLevel.BLOCKER)
    public void fullUserManagementLifecycleScenario() {
        // Step 1: Supervisor creates a new admin
        Player newAdmin = TestDataGenerator.createValidPlayer("admin");
        Response adminCreateResponse = playerClient.createPlayer("supervisor", newAdmin).then()
            .statusCode(200).extract().response();
        int adminId = adminCreateResponse.path("id");
        String adminLogin = adminCreateResponse.path("login");

        // Step 2: New admin creates a new user
        Player newUser = TestDataGenerator.createValidPlayer("user");
        Response userCreateResponse = playerClient.createPlayer(adminLogin, newUser).then()
            .statusCode(200).extract().response();
        int userId = userCreateResponse.path("id");

        // Step 3: Supervisor updates the new user
        Player updateRequest = new Player();
        updateRequest.setAge(45);
        playerClient.updatePlayer("supervisor", userId, updateRequest).then()
            .statusCode(200)
            .body("age", equalTo(45));

        // Step 4: New admin deletes the user
        playerClient.deletePlayer(adminLogin, userId).then()
            .statusCode(204);

        // Verify Step 4: The user should no longer exist
        playerClient.getPlayerById(userId).then()
            .statusCode(404);
    }
}