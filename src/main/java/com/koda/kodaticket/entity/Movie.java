package com.koda.kodaticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "movies",
        uniqueConstraints = @UniqueConstraint(name = "uk_movies_title", columnNames = "title"))
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(length = 50)
    private String genre;

    @Column(name = "age_rating", length = 10)
    private String ageRating;

    @Column(nullable = false)
    private boolean active = true;

    protected Movie() {
    }

    public Movie(String title, Integer durationMinutes, String genre, String ageRating, boolean active) {
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.genre = genre;
        this.ageRating = ageRating;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getAgeRating() { return ageRating; }
    public void setAgeRating(String ageRating) { this.ageRating = ageRating; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
