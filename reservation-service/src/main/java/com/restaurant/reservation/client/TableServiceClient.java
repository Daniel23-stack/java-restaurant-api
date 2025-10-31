package com.restaurant.reservation.client;

import com.restaurant.reservation.dto.TableDTO;

public interface TableServiceClient {
    TableDTO getTableById(String tableId);
    TableDTO updateTableAvailability(String tableId, Boolean available);
}


