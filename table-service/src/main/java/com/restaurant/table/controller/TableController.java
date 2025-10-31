package com.restaurant.table.controller;

import com.restaurant.table.dto.TableDTO;
import com.restaurant.table.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tables")
@RequiredArgsConstructor
@Tag(name = "Table Management", description = "API for managing table availability")
public class TableController {
    private final TableService tableService;

    @GetMapping("/{tableId}")
    @Operation(summary = "Get table details", description = "Returns the details of the specified table, including its availability status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Table found"),
            @ApiResponse(responseCode = "404", description = "Table not found")
    })
    public ResponseEntity<TableDTO> getTable(
            @Parameter(description = "Table identifier", required = true, example = "T001")
            @PathVariable String tableId) {
        TableDTO table = tableService.getTableById(tableId);
        return ResponseEntity.ok(table);
    }

    @PutMapping("/{tableId}")
    @Operation(summary = "Update table availability", description = "Updates the availability status of the specified table")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Table availability updated successfully"),
            @ApiResponse(responseCode = "404", description = "Table not found")
    })
    public ResponseEntity<TableDTO> updateTableAvailability(
            @Parameter(description = "Table identifier", required = true, example = "T001")
            @PathVariable String tableId,
            @RequestBody Map<String, Boolean> request) {
        Boolean available = request.get("available");
        if (available == null) {
            throw new IllegalArgumentException("available field is required");
        }
        TableDTO updatedTable = tableService.updateTableAvailability(tableId, available);
        return ResponseEntity.ok(updatedTable);
    }
}

