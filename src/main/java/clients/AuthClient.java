package clients;

import constants.EndPoints;
import constants.StatusCodes;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import models.AuthRequest;
import models.AuthResponse;

public class AuthClient extends ApiClient {
    private static final Logger log = LogManager.getLogger(AuthClient.class);

    public Response authenticate(String username, String password) {
        log.info("Authenticating user: {}", username);
        AuthRequest authRequest = AuthRequest.builder()
                .username(username)
                .password(password)
                .build();
        return post(EndPoints.AUTH, authRequest);
    }

    public String getAuthToken(String username, String password) {
        Response response = authenticate(username, password);
        validateStatusCode(response, StatusCodes.SUCCESS);
        AuthResponse authResponse = response.as(AuthResponse.class);
        String token = authResponse.getToken();
        log.info("Authentication successful, token obtained");
        return token;
    }
}