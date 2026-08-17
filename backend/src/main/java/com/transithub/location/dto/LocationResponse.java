package com.transithub.location.dto;

import java.math.BigDecimal;
import java.util.List;

public record LocationResponse(
        Long id,
        String code,
        String name,
        String province,
        String country,
        BigDecimal latitude,
        BigDecimal longitude,
        List<String> aliases
) {}
