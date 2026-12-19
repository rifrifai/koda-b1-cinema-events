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

@Entity
@Table(name = "booking_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_booking_items_booking_seat", columnNames = {"booking_id", "showtime_seat_id"}),
        indexes = @Index(name = "idx_booking_items_showtime_seat_id", columnList = "showtime_seat_id"))
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_seat_id", nullable = false)
    private ShowtimeSeat showtimeSeat;

    // Harga disalin saat booking dibuat, sehingga tidak berubah jika harga jadwal diubah kemudian
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    protected BookingItem() {
    }

    public BookingItem(Booking booking, ShowtimeSeat showtimeSeat, BigDecimal price) {
        this.booking = booking;
        this.showtimeSeat = showtimeSeat;
        this.price = price;
    }

    public Long getId() { return id; }
    public Booking getBooking() { return booking; }
    public ShowtimeSeat getShowtimeSeat() { return showtimeSeat; }
    public BigDecimal getPrice() { return price; }
}
