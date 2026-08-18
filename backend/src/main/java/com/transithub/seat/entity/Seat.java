package com.transithub.seat.entity;

import com.transithub.trip.entity.Trip;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seat", uniqueConstraints = {
    @UniqueConstraint(name = "UQ_seat_trip_code", columnNames = {"trip_id", "seat_code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", referencedColumnName = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "seat_code", nullable = false, length = 20)
    private String seatCode;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "AVAILABLE"; // AVAILABLE, HELD, BOOKED

    @Version
    @Column(nullable = false)
    @Builder.Default
    private Long version = 0L;
}
