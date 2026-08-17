package com.transithub.location.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "location_alias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationAlias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_code", referencedColumnName = "code", nullable = false)
    private Location location;

    @Column(nullable = false, length = 150)
    private String alias;

    @Column(name = "normalized_alias", nullable = false, unique = true, length = 150)
    private String normalizedAlias;
}
