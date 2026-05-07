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

import static org.testng.Assert.*;

@Epic("API Automation")
@Feature("Booking Management")
public class BookingTests extends BaseTest {

    @Test(description = "Create a new booking successfully")
    @Story("Create Booking")
    @Description("Test to verify that a new booking can be created successfully")
    public void testCreateBooking() {
        Booking booking = TestDataGenerator.generateRandomBooking();

        Response response = bookingClient.createBooking(booking);

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        BookingResponse bookingResponse = response.as(BookingResponse.class);

        assertNotNull(bookingResponse.getBookingId(), "Booking ID should not be null");
        assertEquals(bookingResponse.getBooking().getFirstName(), booking.getFirstName());
        assertEquals(bookingResponse.getBooking().getLastName(), booking.getLastName());
        assertEquals(bookingResponse.getBooking().getTotalPrice(), booking.getTotalPrice());
    }

    @Test(description = "Get booking by ID")
    @Story("Get Booking")
    @Description("Test to verify that a booking can be retrieved by its ID")
    public void testGetBookingById() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        BookingResponse createdBooking = bookingClient.createBookingAndGetResponse(booking);

        Response response = bookingClient.getBooking(createdBooking.getBookingId());

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        Booking retrievedBooking = response.as(Booking.class);

        assertEquals(retrievedBooking.getFirstName(), booking.getFirstName());
        assertEquals(retrievedBooking.getLastName(), booking.getLastName());
        assertEquals(retrievedBooking.getTotalPrice(), booking.getTotalPrice());
    }

    @Test(description = "Get all bookings")
    @Story("Get All Bookings")
    @Description("Test to verify that all bookings can be retrieved")
    public void testGetAllBookings() {
        Response response = bookingClient.getAllBookings();

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        assertTrue(response.getBody().asString().contains("["), "Response should be an array");
    }

    @Test(description = "Update booking completely")
    @Story("Update Booking")
    @Description("Test to verify that a booking can be updated completely")
    public void testUpdateBooking() {
        Booking originalBooking = TestDataGenerator.generateRandomBooking();
        BookingResponse createdBooking = bookingClient.createBookingAndGetResponse(originalBooking);

        Booking updatedBooking = TestDataGenerator.generateBookingWithSpecificData(
                "UpdatedFirstName", "UpdatedLastName", 999);

        Response updateResponse = bookingClient.updateBooking(
                createdBooking.getBookingId(), updatedBooking, authToken);

        bookingClient.validateStatusCode(updateResponse, StatusCodes.SUCCESS);
        Booking responseBooking = updateResponse.as(Booking.class);

        assertEquals(responseBooking.getFirstName(), "UpdatedFirstName");
        assertEquals(responseBooking.getLastName(), "UpdatedLastName");
        assertEquals(responseBooking.getTotalPrice().intValue(), 999);
    }

    @Test(description = "Delete booking")
    @Story("Delete Booking")
    @Description("Test to verify that a booking can be deleted")
    public void testDeleteBooking() {
        Booking booking = TestDataGenerator.generateRandomBooking();
        BookingResponse createdBooking = bookingClient.createBookingAndGetResponse(booking);

        Response deleteResponse = bookingClient.deleteBooking(createdBooking.getBookingId(), authToken);

        bookingClient.validateStatusCode(deleteResponse, StatusCodes.CREATED);

        Response getResponse = bookingClient.getBooking(createdBooking.getBookingId());
        bookingClient.validateStatusCode(getResponse, StatusCodes.NOT_FOUND);
    }

    @Test(description = "Create booking with invalid data")
    @Story("Negative Tests")
    @Description("Test to verify proper error handling for invalid booking data")
    public void testCreateBookingWithInvalidData() {
        String invalidBookingJson = "{}";

        Response response = bookingClient.post("/booking", invalidBookingJson);

        assertTrue(response.getStatusCode() >= 400, "Should return client error for invalid data");
    }

    @Test(description = "Get non-existent booking")
    @Story("Negative Tests")
    @Description("Test to verify proper error handling for non-existent booking")
    public void testGetNonExistentBooking() {
        int nonExistentId = 999999;

        Response response = bookingClient.getBooking(nonExistentId);

        bookingClient.validateStatusCode(response, StatusCodes.NOT_FOUND);
    }

    @Test(description = "Verify response time is acceptable")
    @Story("Performance Tests")
    @Description("Test to verify that API response time is within acceptable limits")
    public void testResponseTime() {
        Response response = bookingClient.getAllBookings();

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        bookingClient.validateResponseTime(response, 5000); // 5 seconds max
    }
}