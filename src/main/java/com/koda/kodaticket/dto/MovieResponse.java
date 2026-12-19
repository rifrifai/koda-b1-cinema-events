package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.Movie;

public record MovieResponse(Long id, String title, Integer durationMinutes, String genre, String ageRating,
                            boolean active) {

    public static MovieResponse from(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDurationMinutes(),
                movie.getGenre(), movie.getAgeRating(), movie.isActive());
    }
}
