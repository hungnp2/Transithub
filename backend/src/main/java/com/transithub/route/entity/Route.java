package com.transithub.route.entity;

import com.transithub.location.entity.Location;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "route", uniqueConstraints = {
    @UniqueConstraint(name = "UQ_route_origin_destination", columnNames = {"origin_location_code", "destination_location_code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "origin_location_code", referencedColumnName = "code", nullable = false)
    private Location originLocation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "destination_location_code", referencedColumnName = "code", nullable = false)
    private Location destinationLocation;

    @Column(name = "distance_km", precision = 10, scale = 2)
    private BigDecimal distanceKm;

    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDurationMinutes;
}
