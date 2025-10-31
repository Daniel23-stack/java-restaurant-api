package com.restaurant.reservation.exception;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class TableServiceException extends RuntimeException {
    public TableServiceException(String message) {
        super(message);
    }

    public TableServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

