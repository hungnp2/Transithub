package com.transithub.ingestion.fetcher;

import com.transithub.ingestion.dto.RawTripDto;
import com.transithub.ingestion.entity.DataSource;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class HtmlProviderBFetcher implements DataSourceFetcher {

    private final RestTemplate restTemplate;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HtmlProviderBFetcher(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public boolean supports(String sourceType) {
        return "HTML_SCRAPER".equalsIgnoreCase(sourceType) || "WEB_SCRAPE".equalsIgnoreCase(sourceType);
    }

    @Override
    public List<RawTripDto> fetchTrips(DataSource dataSource) {
        try {
            String htmlContent = restTemplate.getForObject(dataSource.getBaseUrl(), String.class);
            if (htmlContent == null || htmlContent.isBlank()) return Collections.emptyList();

            Document doc = Jsoup.parse(htmlContent);
            Elements rows = doc.select("tr.trip-row");
            List<RawTripDto> trips = new ArrayList<>();

            for (Element row : rows) {
                String tripId = row.select(".trip-id").text();
                String operator = row.select(".operator").text();
                String origin = row.select(".origin").text();
                String destination = row.select(".destination").text();
                String departureStr = row.select(".departure").text();
                String arrivalStr = row.select(".arrival").text();
                String priceStr = row.select(".price").text();
                String vehicle = row.select(".vehicle").text();
                String seatsStr = row.select(".seats").text();

                trips.add(new RawTripDto(
                        dataSource.getCode(),
                        tripId,
                        operator,
                        origin,
                        destination,
                        LocalDateTime.parse(departureStr, formatter),
                        LocalDateTime.parse(arrivalStr, formatter),
                        new BigDecimal(priceStr),
                        vehicle,
                        Integer.parseInt(seatsStr),
                        row.outerHtml()
                ));
            }

            return trips;
        } catch (Exception e) {
            throw new RuntimeException("Failed to scrape HTML trips from endpoint: " + dataSource.getBaseUrl(), e);
        }
    }
}
