INSERT INTO movies (title, duration_minutes, genre, age_rating, active) VALUES
    ('Langit di Atas Nusantara', 125, 'Drama',     'SU',  TRUE),
    ('Operasi Garuda',           110, 'Action',    '13+', TRUE),
    ('Malam di Kota Tua',         98, 'Thriller',  '17+', TRUE),
    ('Petualangan Si Kancil',     90, 'Animation', 'SU',  TRUE);

-- 3 jadwal besok untuk setiap studio (tidak saling bertabrakan)
WITH numbered_movies AS (
    SELECT id, duration_minutes, ROW_NUMBER() OVER (ORDER BY id) - 1 AS rn
    FROM movies
),
slots (slot_no, slot_time, price) AS (
    VALUES (0, TIME '10:00', 40000), (1, TIME '13:30', 50000), (2, TIME '17:00', 60000)
)
INSERT INTO showtimes (movie_id, studio_id, start_time, end_time, price)
SELECT nm.id,
       st.id,
       (CURRENT_DATE + 1) + sl.slot_time,
       (CURRENT_DATE + 1) + sl.slot_time + nm.duration_minutes * INTERVAL '1 minute',
       sl.price
FROM studios st
CROSS JOIN slots sl
JOIN numbered_movies nm ON nm.rn = (st.id + sl.slot_no) % 4;

-- Seat inventory untuk semua showtime seed: satu baris per kursi di studio terkait
INSERT INTO showtime_seats (showtime_id, seat_id, status)
SELECT sh.id, se.id, 'AVAILABLE'
FROM showtimes sh
JOIN seats se ON se.studio_id = sh.studio_id;
