package tests;

import base.BaseTest;
import constants.StatusCodes;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import models.AuthResponse;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

@Epic("API Automation")
@Feature("Authentication")
public class AuthTests extends BaseTest {

    @Test(description = "Authenticate with valid credentials")
    @Story("Valid Authentication")
    @Description("Test to verify successful authentication with valid credentials")
    public void testValidAuthentication() {
        Response response = authClient.authenticate("admin", "password123");

        authClient.validateStatusCode(response, StatusCodes.SUCCESS);
        AuthResponse authResponse = response.as(AuthResponse.class);

        assertNotNull(authResponse.getToken(), "Token should not be null");
        assertFalse(authResponse.getToken().isEmpty(), "Token should not be empty");
    }

    @Test(description = "Authentication with invalid username")
    @Story("Invalid Authentication")
    @Description("Test to verify proper error handling for invalid username")
    public void testInvalidUsername() {
        Response response = authClient.authenticate("invaliduser", "password123");

        authClient.validateStatusCode(response, StatusCodes.SUCCESS);
        String responseBody = response.getBody().asString();
        assertTrue(responseBody.contains("Bad credentials"), "Should return error for invalid username");
    }

    @Test(description = "Authentication with invalid password")
    @Story("Invalid Authentication")
    @Description("Test to verify proper error handling for invalid password")
    public void testInvalidPassword() {
        Response response = authClient.authenticate("admin", "wrongpassword");

        authClient.validateStatusCode(response, StatusCodes.SUCCESS);
        String responseBody = response.getBody().asString();
        assertTrue(responseBody.contains("Bad credentials"), "Should return error for invalid password");
    }

    @Test(description = "Authentication with empty credentials")
    @Story("Invalid Authentication")
    @Description("Test to verify proper error handling for empty credentials")
    public void testEmptyCredentials() {
        Response response = authClient.authenticate("", "");

        authClient.validateStatusCode(response, StatusCodes.SUCCESS);
        String responseBody = response.getBody().asString();
        assertTrue(responseBody.contains("Bad credentials"), "Should return error for empty credentials");
    }

    @Test(description = "Authentication response time validation")
    @Story("Performance Tests")
    @Description("Test to verify that authentication response time is acceptable")
    public void testAuthenticationResponseTime() {
        Response response = authClient.authenticate("admin", "password123");

        authClient.validateStatusCode(response, StatusCodes.SUCCESS);
        authClient.validateResponseTime(response, 3000); // 3 seconds max
    }
}