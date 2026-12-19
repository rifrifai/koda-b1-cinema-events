INSERT INTO cinemas (name, city, address) VALUES
    ('KodaTicket Grand Indonesia',   'Jakarta',  'Jl. M.H. Thamrin No. 1, Jakarta Pusat'),
    ('KodaTicket Tunjungan Plaza',   'Surabaya', 'Jl. Basuki Rahmat No. 8-12, Surabaya'),
    ('KodaTicket Paris Van Java',    'Bandung',  'Jl. Sukajadi No. 137-139, Bandung');

-- Setiap cinema punya 3 studio
INSERT INTO studios (cinema_id, name, studio_type)
SELECT c.id, s.name, s.studio_type
FROM cinemas c
CROSS JOIN (VALUES
    ('Studio 1', 'REGULAR'),
    ('Studio 2', 'REGULAR'),
    ('Studio 3', 'PREMIUM')
) AS s(name, studio_type);

-- Setiap studio punya 5 baris (A-E) x 8 kursi = 40 kursi
INSERT INTO seats (studio_id, row_label, seat_number)
SELECT st.id, r.row_label, n.seat_number
FROM studios st
CROSS JOIN (VALUES ('A'), ('B'), ('C'), ('D'), ('E')) AS r(row_label)
CROSS JOIN generate_series(1, 8) AS n(seat_number);
