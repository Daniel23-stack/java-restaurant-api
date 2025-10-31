package com.restaurant.reservation.client;

import com.restaurant.reservation.dto.TableDTO;
import com.restaurant.reservation.exception.TableServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class TableServiceClientImpl implements TableServiceClient {
    private final WebClient.Builder webClientBuilder;

    @Value("${table.service.url}")
    private String tableServiceUrl;

    private WebClient getWebClient() {
        return webClientBuilder
                .baseUrl(tableServiceUrl)
                .build();
    }

    @Override
    public TableDTO getTableById(String tableId) {
        log.debug("Calling Table Service to get table: {}", tableId);
        try {
            return getWebClient()
                    .get()
                    .uri("/tables/{tableId}", tableId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response -> {
                        log.error("Table not found: {}", tableId);
                        return Mono.error(new TableServiceException("Table not found: " + tableId));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, response -> {
                        log.error("Table service error for table: {}", tableId);
                        return Mono.error(new TableServiceException("Table service unavailable"));
                    })
                    .bodyToMono(TableDTO.class)
                    .block();
        } catch (Exception e) {
            log.error("Error calling Table Service: {}", e.getMessage());
            throw new TableServiceException("Failed to communicate with Table Service: " + e.getMessage(), e);
        }
    }

    @Override
    public TableDTO updateTableAvailability(String tableId, Boolean available) {
        log.debug("Calling Table Service to update availability for table: {} to {}", tableId, available);
        try {
            Map<String, Boolean> requestBody = new HashMap<>();
            requestBody.put("available", available);

            return getWebClient()
                    .put()
                    .uri("/tables/{tableId}", tableId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response -> {
                        log.error("Error updating table availability for: {}", tableId);
                        return Mono.error(new TableServiceException("Failed to update table availability"));
                    })
                    .bodyToMono(TableDTO.class)
                    .block();
        } catch (Exception e) {
            log.error("Error updating table availability: {}", e.getMessage());
            throw new TableServiceException("Failed to update table availability: " + e.getMessage(), e);
        }
    }
}

