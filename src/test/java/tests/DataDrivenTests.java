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
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.TestDataGenerator;

import static org.testng.Assert.*;

@Epic("API Automation")
@Feature("Data Driven Testing")
public class DataDrivenTests extends BaseTest {

    @DataProvider(name = "bookingData")
    public Object[][] getBookingData() {
        return new Object[][]{
                {"John", "Doe", 250, true, "Breakfast"},
                {"Jane", "Smith", 350, false, "WiFi"},
                {"Alice", "Johnson", 450, true, "Parking"},
                {"Bob", "Brown", 180, false, "Pool Access"},
                {"Charlie", "Wilson", 520, true, "Late Checkout"}
        };
    }

    @Test(dataProvider = "bookingData", description = "Create bookings with different data sets")
    @Story("Data Driven Booking Creation")
    @Description("Test booking creation with various customer data combinations")
    public void testCreateBookingWithDifferentData(String firstName, String lastName,
                                                   int totalPrice, boolean depositPaid,
                                                   String additionalNeeds) {
        Booking booking = TestDataGenerator.generateBookingWithSpecificData(firstName, lastName, totalPrice);
        booking.setDepositPaid(depositPaid);
        booking.setAdditionalNeeds(additionalNeeds);

        Response response = bookingClient.createBooking(booking);

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        BookingResponse bookingResponse = response.as(BookingResponse.class);

        assertNotNull(bookingResponse.getBookingId(), "Booking ID should not be null");
        assertEquals(bookingResponse.getBooking().getFirstName(), firstName);
        assertEquals(bookingResponse.getBooking().getLastName(), lastName);
        assertEquals(bookingResponse.getBooking().getTotalPrice().intValue(), totalPrice);
        assertEquals(bookingResponse.getBooking().getDepositPaid(), depositPaid);
        assertEquals(bookingResponse.getBooking().getAdditionalNeeds(), additionalNeeds);
    }

    @DataProvider(name = "invalidBookingData")
    public Object[][] getInvalidBookingData() {
        return new Object[][]{
                {null, "Doe", 250, "First name cannot be null"},
                {"", "Smith", 350, "First name cannot be empty"},
                {"John", null, 450, "Last name cannot be null"},
                {"Jane", "", 180, "Last name cannot be empty"},
                {"Alice", "Johnson", -50, "Total price cannot be negative"}
        };
    }

    @Test(dataProvider = "invalidBookingData", description = "Test booking creation with invalid data")
    @Story("Negative Data Validation")
    @Description("Verify API response for invalid booking data (API accepts invalid data)")
    public void testCreateBookingWithInvalidData(String firstName, String lastName,
                                                 int totalPrice, String testDescription) {
        Booking booking = Booking.builder()
                .firstName(firstName)
                .lastName(lastName)
                .totalPrice(totalPrice)
                .depositPaid(true)
                .bookingDates(TestDataGenerator.generateRandomBookingDates())
                .additionalNeeds("Test")
                .build();

        Response response = bookingClient.createBooking(booking);

        // API behavior varies by data type:
        // - null values: returns 500 (server error due to null processing)
        // - empty strings/negative values: returns 200 (accepts invalid data)
        if (firstName == null || lastName == null) {
            // Server errors for null values - this is expected
            assertTrue(response.getStatusCode() == 500,
                      testDescription + " - Expected 500 for null values, got: " + response.getStatusCode());
            System.out.println("INFO: " + testDescription + " - API correctly rejects null values with 500");
        } else {
            // API accepts empty strings and negative values (poor validation)
            bookingClient.validateStatusCode(response, 200);
            System.out.println("WARNING: " + testDescription + " - API should validate this but returns: " + response.getStatusCode());
        }
    }

    @DataProvider(name = "priceRanges")
    public Object[][] getPriceRanges() {
        return new Object[][]{
                {1, 100, "Low price range"},
                {101, 300, "Medium price range"},
                {301, 500, "High price range"},
                {501, 1000, "Premium price range"}
        };
    }

    @Test(dataProvider = "priceRanges", description = "Test bookings across different price ranges")
    @Story("Price Range Testing")
    @Description("Verify booking creation works across various price categories")
    public void testBookingCreationAcrossPriceRanges(int minPrice, int maxPrice, String priceCategory) {
        int randomPrice = minPrice + (int) (Math.random() * (maxPrice - minPrice + 1));
        Booking booking = TestDataGenerator.generateBookingWithSpecificData("Test", "User", randomPrice);

        Response response = bookingClient.createBooking(booking);

        bookingClient.validateStatusCode(response, StatusCodes.SUCCESS);
        BookingResponse bookingResponse = response.as(BookingResponse.class);

        assertTrue(bookingResponse.getBooking().getTotalPrice() >= minPrice &&
                   bookingResponse.getBooking().getTotalPrice() <= maxPrice,
                   priceCategory + " - Price should be within range");
    }
}