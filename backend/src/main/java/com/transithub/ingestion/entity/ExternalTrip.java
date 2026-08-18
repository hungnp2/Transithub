package com.transithub.ingestion.entity;

import com.transithub.trip.entity.Trip;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "external_trip", uniqueConstraints = {
    @UniqueConstraint(name = "UQ_external_trip_source_trip_id", columnNames = {"source_code", "source_trip_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalTrip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_code", referencedColumnName = "code", nullable = false)
    private DataSource source;

    @Column(name = "source_trip_id", nullable = false, length = 200)
    private String sourceTripId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "normalized_trip_id", referencedColumnName = "trip_id")
    private Trip normalizedTrip;

    @Column(name = "raw_price", precision = 18, scale = 2)
    private java.math.BigDecimal rawPrice;

    @Column(name = "raw_payload", columnDefinition = "LONGTEXT")
    private String rawPayload;

    @CreationTimestamp
    @Column(name = "first_seen_at", nullable = false, updatable = false)
    private OffsetDateTime firstSeenAt;

    @UpdateTimestamp
    @Column(name = "last_seen_at", nullable = false)
    private OffsetDateTime lastSeenAt;

    @Column(name = "last_crawled_at", nullable = false)
    @Builder.Default
    private OffsetDateTime lastCrawledAt = OffsetDateTime.now();

    @Column(name = "data_freshness_status", nullable = false, length = 20)
    @Builder.Default
    private String dataFreshnessStatus = "FRESH"; // FRESH, STALE, OUTDATED
}
