package org.sopt.makers.crew.main.external.juso.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 좌표제공 API 결과 (UTM-K, GRS80)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JusoCoordinate(String entX, String entY) {
}
