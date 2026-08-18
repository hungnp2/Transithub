package com.transithub.trip.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.transithub.location.entity.Location;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "trip_stop_point", indexes = {
    @Index(name = "IX_stop_point_trip_type", columnList = "trip_id, stop_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripStopPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", referencedColumnName = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "stop_type", nullable = false, length = 20)
    private String stopType; // PICKUP, DROPOFF

    @Column(name = "stop_name", nullable = false, length = 150)
    private String stopName; // Bến xe Miền Đông, Bến xe An Sương, Bến xe Mỹ Đình...

    @Column(length = 255)
    private String address; // 292 Đinh Bộ Lĩnh, Bình Thạnh...

    @Column(name = "stop_time")
    private OffsetDateTime stopTime;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "location_code", referencedColumnName = "code")
    private Location location;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
