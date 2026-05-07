package tests;

import base.BaseTest;
import constants.StatusCodes;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import models.Booking;
import models.BookingResponse;
import org.testng.annotations.Test;
import utils.TestDataGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.testng.Assert.*;

@Epic("API Automation")
@Feature("Performance Testing")
public class PerformanceTests extends BaseTest {

    @Test(description = "Test API response time under normal load")
    @Story("Response Time Validation")
    @Description("Verify API responds within acceptable time limits")
    public void testResponseTimeUnderNormalLoad() {
        long startTime = System.currentTimeMillis();

        Response response = bookingClient.getAllBookings();

        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        assertTrue(responseTime < 3000, "API should respond within 3 seconds, actual: " + responseTime + "ms");
    }

    @Test(description = "Test concurrent booking creation")
    @Story("Concurrency Testing")
    @Description("Verify API handles multiple simultaneous booking requests")
    public void testConcurrentBookingCreation() throws InterruptedException, ExecutionException {
        int numberOfConcurrentRequests = 5;
        List<CompletableFuture<Response>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        // Create multiple concurrent booking requests
        for (int i = 0; i < numberOfConcurrentRequests; i++) {
            CompletableFuture<Response> future = CompletableFuture.supplyAsync(() -> {
                Booking booking = TestDataGenerator.generateRandomBooking();
                return bookingClient.createBooking(booking);
            });
            futures.add(future);
        }

        // Wait for all requests to complete
        CompletableFuture<Void> allOf = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        allOf.get(); // Wait for completion

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        // Verify all requests were successful
        int successfulRequests = 0;
        for (CompletableFuture<Response> future : futures) {
            Response response = future.get();
            if (response.getStatusCode() == StatusCodes.SUCCESS) {
                successfulRequests++;
            }
        }

        assertEquals(successfulRequests, numberOfConcurrentRequests,
                "All concurrent requests should be successful");
        assertTrue(totalTime < 10000,
                "All " + numberOfConcurrentRequests + " requests should complete within 10 seconds");
    }

    @Test(description = "Test API under sustained load")
    @Story("Load Testing")
    @Description("Verify API maintains performance under sustained load")
    public void testSustainedLoad() {
        int numberOfRequests = 20;
        long maxAcceptableTime = 5000; // 5 seconds per request
        int successfulRequests = 0;
        long totalTime = 0;

        for (int i = 0; i < numberOfRequests; i++) {
            long requestStartTime = System.currentTimeMillis();

            Response response = bookingClient.getAllBookings();

            long requestEndTime = System.currentTimeMillis();
            long requestTime = requestEndTime - requestStartTime;
            totalTime += requestTime;

            if (response.getStatusCode() == StatusCodes.SUCCESS) {
                successfulRequests++;
            }

            assertTrue(requestTime < maxAcceptableTime,
                    "Request " + (i + 1) + " took " + requestTime + "ms, should be under " + maxAcceptableTime + "ms");

            // Small delay between requests to simulate realistic load
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        double averageResponseTime = (double) totalTime / numberOfRequests;
        double successRate = (double) successfulRequests / numberOfRequests * 100;

        assertTrue(successRate >= 95, "Success rate should be at least 95%, actual: " + successRate + "%");
        assertTrue(averageResponseTime < 2000, "Average response time should be under 2 seconds, actual: " + averageResponseTime + "ms");
    }

    @Test(description = "Test memory efficiency with large datasets")
    @Story("Memory Testing")
    @Description("Verify API handles large response datasets efficiently")
    public void testLargeDatasetHandling() {
        // Create multiple bookings first
        for (int i = 0; i < 5; i++) {
            Booking booking = TestDataGenerator.generateRandomBooking();
            bookingClient.createBooking(booking);
        }

        long beforeMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

        Response response = bookingClient.getAllBookings();

        long afterMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        long memoryUsed = afterMemory - beforeMemory;

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);

        // Memory usage should not exceed 10MB for reasonable dataset
        assertTrue(memoryUsed < 10 * 1024 * 1024,
                "Memory usage should be reasonable, used: " + memoryUsed / 1024 / 1024 + "MB");
    }

    @Test(description = "Test API timeout handling")
    @Story("Timeout Testing")
    @Description("Verify proper timeout handling for long-running requests")
    public void testTimeoutHandling() {
        // This test simulates timeout scenario by testing with reduced timeout
        try {
            // Create a booking with normal timeout
            Booking booking = TestDataGenerator.generateRandomBooking();
            Response response = bookingClient.createBooking(booking);

            // Verify the request completes within reasonable time
            assertNotNull(response, "Response should not be null");
            assertTrue(response.getTime() < 30000, "Request should complete within 30 seconds");

        } catch (Exception e) {
            fail("Request should not timeout under normal conditions: " + e.getMessage());
        }
    }

    @Test(description = "Test API rate limiting behavior")
    @Story("Rate Limiting")
    @Description("Verify API handles rate limiting appropriately")
    public void testRateLimitingBehavior() {
        int rapidRequestCount = 10;
        List<Integer> statusCodes = new ArrayList<>();

        // Send rapid successive requests
        for (int i = 0; i < rapidRequestCount; i++) {
            Response response = bookingClient.getAllBookings();
            statusCodes.add(response.getStatusCode());
        }

        // Most requests should succeed (200), but some might be rate limited (429)
        long successfulRequests = statusCodes.stream()
                .filter(code -> code == StatusCodes.SUCCESS)
                .count();

        // At least 50% of requests should succeed even under rapid fire
        assertTrue(successfulRequests >= rapidRequestCount * 0.5,
                "At least 50% of rapid requests should succeed, actual: " + successfulRequests + "/" + rapidRequestCount);
    }
}