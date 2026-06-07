package com.observability.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "\"InferenceLog\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InferenceLog {
    @Id
    private String id;

    @Column(name = "\"conversationId\"", nullable = false)
    private String conversationId;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private Integer latency;

    @Column(name = "\"promptTokens\"", nullable = false)
    private Integer promptTokens;

    @Column(name = "\"completionTokens\"", nullable = false)
    private Integer completionTokens;

    @Column(name = "\"totalTokens\"", nullable = false)
    private Integer totalTokens;

    @Column(nullable = false)
    private String status;

    @Column(name = "\"inputPreview\"", columnDefinition = "TEXT")
    private String inputPreview;

    @Column(name = "\"outputPreview\"", columnDefinition = "TEXT")
    private String outputPreview;

    @Column(name = "\"errorMessage\"", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        if (this.id == null || this.id.isEmpty()) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }
}
