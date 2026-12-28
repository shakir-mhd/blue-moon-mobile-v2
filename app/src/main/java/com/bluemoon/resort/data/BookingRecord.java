package com.bluemoon.resort.data;

import androidx.annotation.NonNull;

/**
 * Immutable record representing a confirmed reservation.
 */
public final class BookingRecord {
    @NonNull
    private final String reference;
    @NonNull
    private final String roomType;
    @NonNull
    private final String roomName;
    @NonNull
    private final String stayType;
    @NonNull
    private final String checkInDate;
    @NonNull
    private final String checkOutDate;
    private final int adults;
    private final int children;
    @NonNull
    private final String firstName;
    @NonNull
    private final String lastName;
    @NonNull
    private final String email;
    @NonNull
    private final String phone;
    @NonNull
    private final String specialRequests;
    private final int nights;
    private final long subtotal;
    private final long tax;
    private final long total;

    public BookingRecord(
            @NonNull String reference,
            @NonNull String roomType,
            @NonNull String roomName,
            @NonNull String stayType,
            @NonNull String checkInDate,
            @NonNull String checkOutDate,
            int adults,
            int children,
            @NonNull String firstName,
            @NonNull String lastName,
            @NonNull String email,
            @NonNull String phone,
            @NonNull String specialRequests,
            int nights,
            long subtotal,
            long tax,
            long total
    ) {
        this.reference = reference;
        this.roomType = roomType;
        this.roomName = roomName;
        this.stayType = stayType;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.adults = adults;
        this.children = children;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.specialRequests = specialRequests;
        this.nights = nights;
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
    }

    @NonNull
    public String getReference() {
        return reference;
    }

    @NonNull
    public String getRoomType() {
        return roomType;
    }

    @NonNull
    public String getRoomName() {
        return roomName;
    }

    @NonNull
    public String getStayType() {
        return stayType;
    }

    @NonNull
    public String getCheckInDate() {
        return checkInDate;
    }

    @NonNull
    public String getCheckOutDate() {
        return checkOutDate;
    }

    public int getAdults() {
        return adults;
    }

    public int getChildren() {
        return children;
    }

    @NonNull
    public String getFirstName() {
        return firstName;
    }

    @NonNull
    public String getLastName() {
        return lastName;
    }

    @NonNull
    public String getEmail() {
        return email;
    }

    @NonNull
    public String getPhone() {
        return phone;
    }

    @NonNull
    public String getSpecialRequests() {
        return specialRequests;
    }

    public int getNights() {
        return nights;
    }

    public long getSubtotal() {
        return subtotal;
    }

    public long getTax() {
        return tax;
    }

    public long getTotal() {
        return total;
    }
}
