package clients;

import config.ConfigManager;
import constants.StatusCodes;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static io.restassured.RestAssured.given;

public class ApiClient {
    private static final Logger log = LogManager.getLogger(ApiClient.class);
    private static final String BASE_URL = ConfigManager.getBaseUrl();

    static {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    public static RequestSpecification getBaseRequestSpec() {
        return given()
                .contentType("application/json")
                .accept("application/json")
                .filter(new RequestLoggingFilter())
                .filter(new ResponseLoggingFilter())
                .filter(new AllureRestAssured());
    }

    public static RequestSpecification getAuthenticatedRequestSpec(String token) {
        return getBaseRequestSpec()
                .cookie("token", token);
    }

    public Response get(String endpoint) {
        log.info("Sending GET request to: {}", endpoint);
        return getBaseRequestSpec()
                .when()
                .get(endpoint);
    }

    public Response post(String endpoint, Object body) {
        log.info("Sending POST request to: {} with body: {}", endpoint, body);
        return getBaseRequestSpec()
                .body(body)
                .when()
                .post(endpoint);
    }

    public Response put(String endpoint, Object body, String token) {
        log.info("Sending PUT request to: {} with body: {}", endpoint, body);
        return getAuthenticatedRequestSpec(token)
                .body(body)
                .when()
                .put(endpoint);
    }

    public Response patch(String endpoint, Object body, String token) {
        log.info("Sending PATCH request to: {} with body: {}", endpoint, body);
        return getAuthenticatedRequestSpec(token)
                .body(body)
                .when()
                .patch(endpoint);
    }

    public Response delete(String endpoint, String token) {
        log.info("Sending DELETE request to: {}", endpoint);
        return getAuthenticatedRequestSpec(token)
                .when()
                .delete(endpoint);
    }

    public void validateStatusCode(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        if (actualStatusCode != expectedStatusCode) {
            log.error("Status code mismatch. Expected: {}, Actual: {}", expectedStatusCode, actualStatusCode);
            throw new AssertionError("Expected status code " + expectedStatusCode + " but got " + actualStatusCode);
        }
        log.info("Status code validation passed: {}", actualStatusCode);
    }

    public void validateResponseTime(Response response, long maxResponseTime) {
        long actualResponseTime = response.getTime();
        if (actualResponseTime > maxResponseTime) {
            log.error("Response time exceeded. Expected: {}ms, Actual: {}ms", maxResponseTime, actualResponseTime);
            throw new AssertionError("Response time " + actualResponseTime + "ms exceeded maximum " + maxResponseTime + "ms");
        }
        log.info("Response time validation passed: {}ms", actualResponseTime);
    }
}