package com.transithub.location.service;

import com.transithub.common.exception.ResourceNotFoundException;
import com.transithub.location.dto.LocationResponse;
import com.transithub.location.entity.Location;
import com.transithub.location.entity.LocationAlias;
import com.transithub.location.repository.LocationAliasRepository;
import com.transithub.location.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class LocationService {

    private final LocationRepository locationRepository;
    private final LocationAliasRepository locationAliasRepository;

    public LocationService(LocationRepository locationRepository, LocationAliasRepository locationAliasRepository) {
        this.locationRepository = locationRepository;
        this.locationAliasRepository = locationAliasRepository;
    }

    public List<LocationResponse> getAllLocations() {
        return locationRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public LocationResponse getLocationByCode(String code) {
        Location location = locationRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found with code: " + code));
        return mapToResponse(location);
    }

    public List<LocationResponse> searchLocations(String query) {
        if (query == null || query.isBlank()) {
            return getAllLocations();
        }

        String normalizedQuery = normalizeString(query);
        
        // 1. Try finding by exact normalized alias match
        Optional<LocationAlias> aliasMatch = locationAliasRepository.findByNormalizedAlias(normalizedQuery);
        if (aliasMatch.isPresent()) {
            return List.of(mapToResponse(aliasMatch.get().getLocation()));
        }

        // 2. Fallback to containing search on code, name, or province
        return locationRepository.findAll().stream()
                .filter(l -> l.getCode().equalsIgnoreCase(query) ||
                        normalizeString(l.getName()).contains(normalizedQuery) ||
                        normalizeString(l.getProvince()).contains(normalizedQuery))
                .map(this::mapToResponse)
                .toList();
    }

    private LocationResponse mapToResponse(Location location) {
        List<String> aliasList = location.getAliases() != null ?
                location.getAliases().stream().map(LocationAlias::getAlias).toList() : List.of();
        return new LocationResponse(
                location.getId(),
                location.getCode(),
                location.getName(),
                location.getProvince(),
                location.getCountry(),
                location.getLatitude(),
                location.getLongitude(),
                aliasList
        );
    }

    private String normalizeString(String input) {
        if (input == null) return "";
        String temp = Normalizer.normalize(input.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return temp.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").replace("đ", "d");
    }
}
