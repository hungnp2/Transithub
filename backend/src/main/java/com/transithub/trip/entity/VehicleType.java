package com.transithub.trip.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "vehicle_type")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleType {

    @Id
    @Column(length = 30)
    private String code; // SLEEPER, LIMOUSINE, SEATER, CABIN

    @Column(nullable = false, length = 100)
    private String name; // Xe Giường Nằm, Xe Limousine VIP...

    @Column(length = 255)
    private String description;

    @Column(name = "default_seats", nullable = false)
    @Builder.Default
    private Integer defaultSeats = 40;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String category = "BUS";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
