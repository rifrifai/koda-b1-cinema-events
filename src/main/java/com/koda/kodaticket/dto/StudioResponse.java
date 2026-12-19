package com.koda.kodaticket.dto;

import com.koda.kodaticket.entity.Studio;
import com.koda.kodaticket.entity.StudioType;

public record StudioResponse(Long id, String name, StudioType studioType, Long cinemaId, String cinemaName) {

    public static StudioResponse from(Studio studio) {
        return new StudioResponse(
                studio.getId(),
                studio.getName(),
                studio.getStudioType(),
                studio.getCinema().getId(),
                studio.getCinema().getName());
    }
}
