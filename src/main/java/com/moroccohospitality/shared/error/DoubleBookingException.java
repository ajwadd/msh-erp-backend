package com.moroccohospitality.shared.error;

public class DoubleBookingException extends BusinessException {
    public DoubleBookingException(String message) {
        super(message);
    }
}
