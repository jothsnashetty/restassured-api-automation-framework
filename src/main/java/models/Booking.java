package models;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Booking {
    @JsonProperty("firstname")
    private String firstName;

    @JsonProperty("lastname")
    private String lastName;

    @JsonProperty("totalprice")
    private Integer totalPrice;

    @JsonProperty("depositpaid")
    private Boolean depositPaid;

    @JsonProperty("bookingdates")
    private BookingDates bookingDates;

    @JsonProperty("additionalneeds")
    private String additionalNeeds;

    public Booking() {}

    public Booking(String firstName, String lastName, Integer totalPrice, Boolean depositPaid, BookingDates bookingDates, String additionalNeeds) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.totalPrice = totalPrice;
        this.depositPaid = depositPaid;
        this.bookingDates = bookingDates;
        this.additionalNeeds = additionalNeeds;
    }

    public static BookingBuilder builder() {
        return new BookingBuilder();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Integer getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Integer totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Boolean getDepositPaid() {
        return depositPaid;
    }

    public void setDepositPaid(Boolean depositPaid) {
        this.depositPaid = depositPaid;
    }

    public BookingDates getBookingDates() {
        return bookingDates;
    }

    public void setBookingDates(BookingDates bookingDates) {
        this.bookingDates = bookingDates;
    }

    public String getAdditionalNeeds() {
        return additionalNeeds;
    }

    public void setAdditionalNeeds(String additionalNeeds) {
        this.additionalNeeds = additionalNeeds;
    }

    public static class BookingBuilder {
        private String firstName;
        private String lastName;
        private Integer totalPrice;
        private Boolean depositPaid;
        private BookingDates bookingDates;
        private String additionalNeeds;

        public BookingBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public BookingBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public BookingBuilder totalPrice(Integer totalPrice) {
            this.totalPrice = totalPrice;
            return this;
        }

        public BookingBuilder depositPaid(Boolean depositPaid) {
            this.depositPaid = depositPaid;
            return this;
        }

        public BookingBuilder bookingDates(BookingDates bookingDates) {
            this.bookingDates = bookingDates;
            return this;
        }

        public BookingBuilder additionalNeeds(String additionalNeeds) {
            this.additionalNeeds = additionalNeeds;
            return this;
        }

        public Booking build() {
            return new Booking(firstName, lastName, totalPrice, depositPaid, bookingDates, additionalNeeds);
        }
    }
}