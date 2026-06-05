package com.urlshortener.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "click_events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClickEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 10)
    private String shortCode;

    @Column(name = "clicked_at", nullable = false)
    private Instant clickedAt;

    @Column(name = "country", length = 2)
    private String country;

    @Column(name = "device_type", length = 20)
    private String deviceType;

    @Column(name = "browser", length = 50)
    private String browser;

    @Column(name = "referer", columnDefinition = "TEXT")
    private String referer;

    @Column(name = "event_uuid", nullable = false, unique = true)
    private UUID eventUuid;

    @PrePersist
    public void prePersist() {
        if (clickedAt == null) clickedAt = Instant.now();
    }
}
