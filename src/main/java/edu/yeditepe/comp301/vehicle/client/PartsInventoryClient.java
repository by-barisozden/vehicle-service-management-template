package edu.yeditepe.comp301.vehicle.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import edu.yeditepe.comp301.vehicle.exception.*;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.math.*;

@Component
public class PartsInventoryClient {
    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder b, @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }
    // TODO: synchronous getPart(id) and checkAvailability(id, quantity) calls.

    public PartResponse getPart(Long id) {
        try {
            return client.get().uri("/api/parts/{id}", id)
                    .retrieve()
                    .onStatus(s -> s.value() == 404, (req, res) -> {
                        throw new ResourceNotFoundException("Part not found: " + id);
                    })
                    .body(PartResponse.class);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new PartsServiceUnavailableException("Parts Inventory Service is unavailable");
        }
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        try {
            return client.get().uri("/api/parts/{id}/availability?quantity={q}", id, quantity)
                    .retrieve()
                    .onStatus(s -> s.value() == 404, (req, res) -> {
                        throw new ResourceNotFoundException("Part not found: " + id);
                    })
                    .body(AvailabilityResponse.class);
        } catch (ResourceAccessException | HttpServerErrorException e) {
            throw new PartsServiceUnavailableException("Parts Inventory Service is unavailable");
        }
    }

    public record PartResponse(Long id,String partName,BigDecimal unitPrice,int availableQuantity){}

    public record AvailabilityResponse(Long partId,int requestedQuantity,int availableQuantity,boolean available){}
}

