package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.SeatStatus;

public record SeatStatusCount(SeatStatus status, Long total) {
}
