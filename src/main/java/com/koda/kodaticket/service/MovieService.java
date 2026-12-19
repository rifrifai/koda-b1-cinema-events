package com.koda.kodaticket.service;

import com.koda.kodaticket.dto.MovieRequest;
import com.koda.kodaticket.dto.MovieResponse;
import com.koda.kodaticket.dto.PageResponse;
import com.koda.kodaticket.entity.Movie;
import com.koda.kodaticket.exception.DuplicateResourceException;
import com.koda.kodaticket.exception.ResourceInUseException;
import com.koda.kodaticket.exception.ResourceNotFoundException;
import com.koda.kodaticket.repository.MovieRepository;
import com.koda.kodaticket.repository.ShowtimeRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;

    public MovieService(MovieRepository movieRepository, ShowtimeRepository showtimeRepository) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
    }

    public PageResponse<MovieResponse> findAll(String title, Pageable pageable) {
        String filter = title == null ? "" : title.trim();
        return PageResponse.from(
                movieRepository.findByTitleContainingIgnoreCase(filter, pageable).map(MovieResponse::from));
    }

    public MovieResponse findById(Long id) {
        return MovieResponse.from(getMovie(id));
    }

    @Transactional
    public MovieResponse create(MovieRequest request) {
        String title = request.title().trim();
        if (movieRepository.existsByTitleIgnoreCase(title)) {
            throw new DuplicateResourceException("Film dengan judul '" + title + "' sudah ada");
        }
        boolean active = request.active() == null || request.active();
        Movie movie = new Movie(title, request.durationMinutes(), request.genre(), request.ageRating(), active);
        return MovieResponse.from(movieRepository.save(movie));
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = getMovie(id);
        String title = request.title().trim();
        if (movieRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
            throw new DuplicateResourceException("Film dengan judul '" + title + "' sudah ada");
        }
        movie.setTitle(title);
        movie.setDurationMinutes(request.durationMinutes());
        movie.setGenre(request.genre());
        movie.setAgeRating(request.ageRating());
        if (request.active() != null) {
            movie.setActive(request.active());
        }
        return MovieResponse.from(movie);
    }

    @Transactional
    public void delete(Long id) {
        Movie movie = getMovie(id);
        if (showtimeRepository.existsByMovieId(id)) {
            throw new ResourceInUseException("Film masih memiliki jadwal tayang dan tidak bisa dihapus");
        }
        movieRepository.delete(movie);
    }

    private Movie getMovie(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film dengan id " + id + " tidak ditemukan"));
    }
}
