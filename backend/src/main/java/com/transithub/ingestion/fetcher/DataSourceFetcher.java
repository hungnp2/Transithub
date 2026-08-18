package com.transithub.ingestion.fetcher;

import com.transithub.ingestion.dto.RawTripDto;
import com.transithub.ingestion.entity.DataSource;

import java.util.List;

public interface DataSourceFetcher {
    boolean supports(String sourceType);
    List<RawTripDto> fetchTrips(DataSource dataSource);
}
