package clients;

import constants.EndPoints;
import constants.StatusCodes;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import models.Booking;
import models.BookingResponse;

public class BookingClient extends ApiClient {
    private static final Logger log = LogManager.getLogger(BookingClient.class);

    public Response createBooking(Booking booking) {
        log.info("Creating booking for: {} {}", booking.getFirstName(), booking.getLastName());
        return post(EndPoints.BOOKING, booking);
    }

    public Response getBooking(int bookingId) {
        log.info("Getting booking with ID: {}", bookingId);
        return get(EndPoints.BOOKING_BY_ID.replace("{id}", String.valueOf(bookingId)));
    }

    public Response getAllBookings() {
        log.info("Getting all bookings");
        return get(EndPoints.BOOKING);
    }

    public Response updateBooking(int bookingId, Booking booking, String token) {
        log.info("Updating booking with ID: {}", bookingId);
        return put(EndPoints.BOOKING_BY_ID.replace("{id}", String.valueOf(bookingId)), booking, token);
    }

    public Response partialUpdateBooking(int bookingId, Object partialBooking, String token) {
        log.info("Partially updating booking with ID: {}", bookingId);
        return patch(EndPoints.BOOKING_BY_ID.replace("{id}", String.valueOf(bookingId)), partialBooking, token);
    }

    public Response deleteBooking(int bookingId, String token) {
        log.info("Deleting booking with ID: {}", bookingId);
        return delete(EndPoints.BOOKING_BY_ID.replace("{id}", String.valueOf(bookingId)), token);
    }

    public BookingResponse createBookingAndGetResponse(Booking booking) {
        Response response = createBooking(booking);
        validateStatusCode(response, StatusCodes.SUCCESS);
        return response.as(BookingResponse.class);
    }

    public Booking getBookingAndValidate(int bookingId) {
        Response response = getBooking(bookingId);
        validateStatusCode(response, StatusCodes.SUCCESS);
        return response.as(Booking.class);
    }
}