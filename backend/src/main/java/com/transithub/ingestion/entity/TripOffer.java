package com.transithub.ingestion.entity;

import com.transithub.trip.entity.Trip;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "trip_offer", uniqueConstraints = {
    @UniqueConstraint(name = "UQ_trip_offer_source_trip", columnNames = {"source_code", "source_trip_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", referencedColumnName = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "source_code", referencedColumnName = "code", nullable = false)
    private DataSource source;

    @Column(name = "source_trip_id", nullable = false, length = 200)
    private String sourceTripId;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @Column(name = "available_seats")
    private Integer availableSeats;

    @Column(name = "booking_url", length = 1000)
    private String bookingUrl;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "ACTIVE";

    @UpdateTimestamp
    @Column(name = "last_updated_at", nullable = false)
    private OffsetDateTime lastUpdatedAt;
}
