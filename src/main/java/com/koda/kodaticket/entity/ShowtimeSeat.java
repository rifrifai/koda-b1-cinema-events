package com.koda.kodaticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "showtime_seats",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_showtime_seats_showtime_seat", columnNames = {"showtime_id", "seat_id"}),
        indexes = {
                @Index(name = "idx_showtime_seats_showtime_status", columnList = "showtime_id, status"),
                @Index(name = "idx_showtime_seats_seat_id", columnList = "seat_id")
        })
public class ShowtimeSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many ShowtimeSeat -> One Showtime (lazy)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    // Many ShowtimeSeat -> One Seat (lazy)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SeatStatus status = SeatStatus.AVAILABLE;

    protected ShowtimeSeat() {
    }

    public ShowtimeSeat(Showtime showtime, Seat seat, SeatStatus status) {
        this.showtime = showtime;
        this.seat = seat;
        this.status = status;
    }

    public Long getId() { return id; }
    public Showtime getShowtime() { return showtime; }
    public Seat getSeat() { return seat; }
    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }
}
