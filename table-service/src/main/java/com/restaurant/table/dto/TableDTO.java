package com.restaurant.table.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Table information")
public class TableDTO {
    @Schema(description = "Unique table identifier", example = "T001")
    private String tableId;

    @Schema(description = "Table capacity", example = "4")
    private Integer capacity;

    @Schema(description = "Table location", example = "Window")
    private String location;

    @Schema(description = "Table availability status", example = "true")
    private Boolean available;
}


