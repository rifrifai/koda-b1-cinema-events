package com.koda.kodaticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "showtimes",
        uniqueConstraints = @UniqueConstraint(name = "uk_showtimes_studio_start", columnNames = {"studio_id", "start_time"}),
        indexes = {
                @Index(name = "idx_showtimes_studio_time", columnList = "studio_id, start_time, end_time"),
                @Index(name = "idx_showtimes_movie_start", columnList = "movie_id, start_time"),
                @Index(name = "idx_showtimes_start_time", columnList = "start_time")
        })
public class Showtime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many Showtime -> One Movie (lazy)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    // Many Showtime -> One Studio (lazy)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "studio_id", nullable = false)
    private Studio studio;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    protected Showtime() {
    }

    public Showtime(Movie movie, Studio studio, LocalDateTime startTime, LocalDateTime endTime, BigDecimal price) {
        this.movie = movie;
        this.studio = studio;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = price;
    }

    public Long getId() { return id; }
    public Movie getMovie() { return movie; }
    public Studio getStudio() { return studio; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public BigDecimal getPrice() { return price; }
}
