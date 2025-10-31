package com.restaurant.table.service;

import com.restaurant.table.dto.TableDTO;
import com.restaurant.table.exception.TableNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class TableService {
    // Hardcoded table data
    private final Map<String, TableDTO> tables = new HashMap<>();

    public TableService() {
        // Initialize hardcoded table data
        initializeTables();
    }

    private void initializeTables() {
        tables.put("T001", TableDTO.builder()
                .tableId("T001")
                .capacity(4)
                .location("Window")
                .available(true)
                .build());

        tables.put("T002", TableDTO.builder()
                .tableId("T002")
                .capacity(2)
                .location("Corner")
                .available(false)
                .build());

        tables.put("T003", TableDTO.builder()
                .tableId("T003")
                .capacity(6)
                .location("Center")
                .available(true)
                .build());

        tables.put("T004", TableDTO.builder()
                .tableId("T004")
                .capacity(8)
                .location("Balcony")
                .available(false)
                .build());
    }

    public TableDTO getTableById(String tableId) {
        log.debug("Fetching table with tableId: {}", tableId);
        TableDTO table = tables.get(tableId);
        if (table == null) {
            throw new TableNotFoundException("Table not found with tableId: " + tableId);
        }
        return table;
    }

    public TableDTO updateTableAvailability(String tableId, Boolean available) {
        log.debug("Updating availability for tableId: {} to {}", tableId, available);
        TableDTO table = tables.get(tableId);
        if (table == null) {
            throw new TableNotFoundException("Table not found with tableId: " + tableId);
        }
        
        // Update availability
        TableDTO updatedTable = TableDTO.builder()
                .tableId(table.getTableId())
                .capacity(table.getCapacity())
                .location(table.getLocation())
                .available(available)
                .build();
        
        tables.put(tableId, updatedTable);
        log.info("Table availability updated for tableId: {} to {}", tableId, available);
        return updatedTable;
    }
}
