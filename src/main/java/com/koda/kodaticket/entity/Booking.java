package com.koda.kodaticket.entity;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_bookings_user_created", columnList = "user_id, created_at"),
        @Index(name = "idx_bookings_showtime_id", columnList = "showtime_id")
})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "showtime_id", nullable = false)
    private Showtime showtime;

    // Status awal selalu PENDING_PAYMENT. Perubahan status berikutnya dilakukan lewat
    // atomic update (lihat BookingRepository), bukan lewat setter entity.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING_PAYMENT;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BookingItem> items = new ArrayList<>();

    protected Booking() {
    }

    public Booking(User user, Showtime showtime, LocalDateTime createdAt, LocalDateTime expiresAt,
                   BigDecimal totalAmount) {
        this.user = user;
        this.showtime = showtime;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.totalAmount = totalAmount;
    }

    public void addItem(ShowtimeSeat showtimeSeat, BigDecimal price) {
        items.add(new BookingItem(this, showtimeSeat, price));
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Showtime getShowtime() { return showtime; }
    public BookingStatus getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public List<BookingItem> getItems() { return items; }
}
