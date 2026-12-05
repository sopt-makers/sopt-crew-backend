package org.sopt.makers.crew.main.external.juso.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JusoResponse<T>(Results<T> results) {

	private static final String SUCCESS_CODE = "0";

	public boolean isSuccess() {
		return results != null && results.common() != null && SUCCESS_CODE.equals(results.common().errorCode());
	}

	public String errorMessage() {
		if (results == null || results.common() == null) {
			return "empty response";
		}
		return results.common().errorCode() + " " + results.common().errorMessage();
	}

	public List<T> items() {
		if (results == null || results.juso() == null) {
			return List.of();
		}
		return results.juso();
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Results<T>(Common common, List<T> juso) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Common(String errorCode, String errorMessage, String totalCount) {
	}
}
