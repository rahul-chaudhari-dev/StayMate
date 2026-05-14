package com.java.example.StayMate.dto;

import lombok.Data;

@Data
public class PaymentVerificationRequestDto {

    private Long bookingId;

    private String razorpay_order_id;

    private String razorpay_payment_id;

    private String razorpay_signature;
}
