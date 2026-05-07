package utils;

import models.Booking;
import models.BookingDates;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class TestDataGenerator {
    private static final Random random = new Random();
    private static final String[] FIRST_NAMES = {"John", "Jane", "Alice", "Bob", "Charlie", "Diana", "Eve", "Frank"};
    private static final String[] LAST_NAMES = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis"};
    private static final String[] ADDITIONAL_NEEDS = {"Breakfast", "WiFi", "Parking", "Pool Access", "Gym Access", "Late Checkout"};

    public static Booking generateRandomBooking() {
        return Booking.builder()
                .firstName(getRandomFirstName())
                .lastName(getRandomLastName())
                .totalPrice(generateRandomPrice())
                .depositPaid(random.nextBoolean())
                .bookingDates(generateRandomBookingDates())
                .additionalNeeds(getRandomAdditionalNeed())
                .build();
    }

    public static Booking generateBookingWithSpecificData(String firstName, String lastName, int totalPrice) {
        return Booking.builder()
                .firstName(firstName)
                .lastName(lastName)
                .totalPrice(totalPrice)
                .depositPaid(true)
                .bookingDates(generateRandomBookingDates())
                .additionalNeeds("Breakfast")
                .build();
    }

    private static String getRandomFirstName() {
        return FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
    }

    private static String getRandomLastName() {
        return LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    private static int generateRandomPrice() {
        return random.nextInt(500) + 100; // Price between 100-599
    }

    private static String getRandomAdditionalNeed() {
        return ADDITIONAL_NEEDS[random.nextInt(ADDITIONAL_NEEDS.length)];
    }

    public static BookingDates generateRandomBookingDates() {
        LocalDate today = LocalDate.now();
        LocalDate checkIn = today.plusDays(random.nextInt(30) + 1); // 1-30 days from today
        LocalDate checkOut = checkIn.plusDays(random.nextInt(7) + 1); // 1-7 days after check-in

        return BookingDates.builder()
                .checkIn(checkIn.format(DateTimeFormatter.ISO_LOCAL_DATE))
                .checkOut(checkOut.format(DateTimeFormatter.ISO_LOCAL_DATE))
                .build();
    }
}