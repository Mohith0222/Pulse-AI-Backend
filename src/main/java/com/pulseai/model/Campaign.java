package com.pulseai.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "campaigns")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String goal;

    @Column(length = 30)
    @Builder.Default
    private String status = "DRAFT";

    @Column(length = 20)
    private String channel;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "audience_reason", columnDefinition = "TEXT")
    private String audienceReason;

    @Column(name = "segment_explanation", columnDefinition = "TEXT")
    private String segmentExplanation;

    @Column(name = "audience_size")
    private Integer audienceSize;

    @Column(name = "forecast_open_rate", precision = 5, scale = 2)
    private BigDecimal forecastOpenRate;

    @Column(name = "forecast_click_rate", precision = 5, scale = 2)
    private BigDecimal forecastClickRate;

    @Column(name = "forecast_conversion_rate", precision = 5, scale = 2)
    private BigDecimal forecastConversionRate;

    @Column(name = "subject_line", columnDefinition = "TEXT")
    private String subjectLine;

    @Column(columnDefinition = "TEXT")
    private String cta;

    @Column(name = "critic_score")
    private Integer criticScore;

    @Column(name = "critic_feedback", columnDefinition = "TEXT")
    private String criticFeedback;

    @Column(name = "critic_strengths", columnDefinition = "TEXT")
    private String criticStrengths;

    @Column(name = "critic_risks", columnDefinition = "TEXT")
    private String criticRisks;

    @Column(name = "critic_recommendations", columnDefinition = "TEXT")
    private String criticRecommendations;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "campaign", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Communication> communications;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
