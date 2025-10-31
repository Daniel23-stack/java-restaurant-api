package com.restaurant.table.exception;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class TableNotFoundException extends RuntimeException {
    public TableNotFoundException(String message) {
        super(message);
    }
}

