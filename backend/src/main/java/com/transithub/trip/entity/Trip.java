package com.transithub.trip.entity;

import com.transithub.operator.entity.TransportOperator;
import com.transithub.route.entity.Route;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "trip", indexes = {
    @Index(name = "IX_trip_id", columnList = "trip_id"),
    @Index(name = "IX_trip_route_departure", columnList = "route_id, departure_time"),
    @Index(name = "IX_trip_operator_departure", columnList = "operator_code, departure_time")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false, unique = true, length = 100)
    private String tripId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "operator_code", referencedColumnName = "operator_code", nullable = false)
    private TransportOperator operator;

    @Column(name = "departure_time", nullable = false)
    private OffsetDateTime departureTime;

    @Column(name = "arrival_time", nullable = false)
    private OffsetDateTime arrivalTime;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_type_code", referencedColumnName = "code", nullable = false)
    private VehicleType vehicleType;

    @Column(name = "total_seats", nullable = false)
    @Builder.Default
    private Integer totalSeats = 40;

    @Column(name = "base_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal basePrice;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "SCHEDULED";

    @Column(name = "canonical_trip_key", length = 255)
    private String canonicalTripKey;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
