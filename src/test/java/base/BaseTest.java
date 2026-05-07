package base;

import clients.AuthClient;
import clients.BookingClient;
import config.ConfigManager;
import reports.ExtentManager;
import com.aventstack.extentreports.ExtentTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import java.lang.reflect.Method;

public class BaseTest {
    private static final Logger log = LogManager.getLogger(BaseTest.class);
    protected BookingClient bookingClient;
    protected AuthClient authClient;
    protected String authToken;

    @BeforeSuite
    public void setupSuite() {
        log.info("Starting test suite execution");
        log.info("Environment: {}", ConfigManager.getEnvironment());
        log.info("Base URL: {}", ConfigManager.getBaseUrl());
    }

    @BeforeMethod
    public void setupTest(Method method) {
        String testName = method.getName();
        log.info("Starting test: {}", testName);

        ExtentTest test = ExtentManager.getInstance().createTest(testName);
        ExtentManager.setTest(test);

        bookingClient = new BookingClient();
        authClient = new AuthClient();

        try {
            authToken = authClient.getAuthToken("admin", "password123");
            log.info("Authentication successful");
        } catch (Exception e) {
            log.warn("Authentication failed, some tests may not work: {}", e.getMessage());
        }
    }

    @AfterMethod
    public void teardownTest() {
        ExtentManager.removeTest();
        log.info("Test completed");
    }

    @AfterSuite
    public void teardownSuite() {
        ExtentManager.flush();
        log.info("Test suite execution completed");
    }
}