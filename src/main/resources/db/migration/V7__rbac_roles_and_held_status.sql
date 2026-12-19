-- Role: ADMIN diganti menjadi SUPER_ADMIN, ditambah CINEMA_ADMIN
ALTER TABLE roles DROP CONSTRAINT ck_roles_name;
UPDATE roles SET name = 'SUPER_ADMIN' WHERE name = 'ADMIN';
INSERT INTO roles (name) VALUES ('CINEMA_ADMIN');
ALTER TABLE roles ADD CONSTRAINT ck_roles_name CHECK (name IN ('CUSTOMER', 'CINEMA_ADMIN', 'SUPER_ADMIN'));

-- Status kursi: RESERVED diganti HELD
ALTER TABLE showtime_seats DROP CONSTRAINT ck_showtime_seats_status;
UPDATE showtime_seats SET status = 'HELD' WHERE status = 'RESERVED';
ALTER TABLE showtime_seats ADD CONSTRAINT ck_showtime_seats_status CHECK (status IN ('AVAILABLE', 'HELD', 'BOOKED'));
