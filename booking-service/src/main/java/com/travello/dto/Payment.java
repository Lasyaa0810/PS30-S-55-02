package com.travello.dto;

public class Payment {

    private Long bookingId;

    private Long userId;

    private Double amount;

    private String status;

    public Payment() {
    }

    public Payment(
            Long bookingId,
            Long userId,
            Double amount,
            String status) {

        this.bookingId = bookingId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}