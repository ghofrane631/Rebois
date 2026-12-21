package com.reboistn.foretservice.dto.response;

import com.reboistn.foretservice.entity.TypePoint;

public record PointResponse(Long id, TypePoint type, String nom, Double latitude, Double longitude) {
}
