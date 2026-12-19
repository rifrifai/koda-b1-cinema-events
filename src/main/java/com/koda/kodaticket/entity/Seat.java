package com.koda.kodaticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "seats",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_seats_studio_row_number",
                columnNames = {"studio_id", "row_label", "seat_number"}))
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "row_label", nullable = false, length = 3)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    // Many Seat -> One Studio (lazy)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "studio_id", nullable = false)
    private Studio studio;

    protected Seat() {
    }

    public Seat(Studio studio, String rowLabel, Integer seatNumber) {
        this.studio = studio;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
    }

    public Long getId() { return id; }
    public String getRowLabel() { return rowLabel; }
    public Integer getSeatNumber() { return seatNumber; }
    public Studio getStudio() { return studio; }
}
