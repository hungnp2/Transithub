package com.transithub.ingestion.fetcher;

import com.transithub.ingestion.dto.RawTripDto;
import com.transithub.ingestion.entity.DataSource;
import com.transithub.ingestion.mock.ProviderATripDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Component
public class JsonProviderAFetcher implements DataSourceFetcher {

    private final RestTemplate restTemplate;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public JsonProviderAFetcher(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public boolean supports(String sourceType) {
        return "JSON_API".equalsIgnoreCase(sourceType) || "REST".equalsIgnoreCase(sourceType);
    }

    @Override
    public List<RawTripDto> fetchTrips(DataSource dataSource) {
        try {
            ResponseEntity<List<ProviderATripDto>> response = restTemplate.exchange(
                    dataSource.getBaseUrl(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<ProviderATripDto>>() {}
            );

            List<ProviderATripDto> body = response.getBody();
            if (body == null) return Collections.emptyList();

            return body.stream().map(dto -> new RawTripDto(
                    dataSource.getCode(),
                    dto.providerTripId(),
                    dto.operatorCode(),
                    dto.originName(),
                    dto.destinationName(),
                    LocalDateTime.parse(dto.departureTime(), formatter),
                    LocalDateTime.parse(dto.arrivalTime(), formatter),
                    dto.price(),
                    dto.busType(),
                    dto.totalSeats(),
                    dto.toString()
            )).toList();

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch JSON trips from endpoint: " + dataSource.getBaseUrl(), e);
        }
    }
}
