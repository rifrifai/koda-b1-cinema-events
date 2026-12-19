-- Cek jadwal bertabrakan: WHERE studio_id = ? AND start_time < ? AND end_time > ?
CREATE INDEX idx_showtimes_studio_time ON showtimes (studio_id, start_time, end_time);

-- Filter jadwal per film + rentang waktu
CREATE INDEX idx_showtimes_movie_start ON showtimes (movie_id, start_time);

-- Filter dan sorting berdasarkan waktu tayang
CREATE INDEX idx_showtimes_start_time ON showtimes (start_time);

-- Peta kursi dan ringkasan ketersediaan per status
-- (unique showtime_id + seat_id sudah otomatis ber-index; ini untuk filter status)
CREATE INDEX idx_showtime_seats_showtime_status ON showtime_seats (showtime_id, status);

-- Index untuk FK ke seats (cek "kursi dipakai showtime?" dan join)
CREATE INDEX idx_showtime_seats_seat_id ON showtime_seats (seat_id);

-- Pencarian film berdasarkan judul
CREATE INDEX idx_movies_title_lower ON movies (LOWER(title));
