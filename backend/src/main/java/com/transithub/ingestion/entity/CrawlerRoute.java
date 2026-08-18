package com.transithub.ingestion.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "crawler_route", uniqueConstraints = {
    @UniqueConstraint(name = "UQ_crawler_route_dep_dest", columnNames = {"departure_code", "destination_code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrawlerRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "departure_code", nullable = false, length = 50)
    private String departureCode;

    @Column(name = "departure_name", nullable = false, length = 255)
    private String departureName;

    @Column(name = "destination_code", nullable = false, length = 50)
    private String destinationCode;

    @Column(name = "destination_name", nullable = false, length = 255)
    private String destinationName;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String region = "INTRACITY";

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 1;

    @Column(name = "crawl_outbound", nullable = false)
    @Builder.Default
    private Boolean crawlOutbound = true;

    @Column(name = "crawl_return", nullable = false)
    @Builder.Default
    private Boolean crawlReturn = true;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
