package org.sopt.makers.crew.main.soptmap.service;

import java.util.regex.Pattern;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;
import org.sopt.makers.crew.main.global.exception.BadRequestException;
import org.sopt.makers.crew.main.global.exception.ErrorStatus;
import org.sopt.makers.crew.main.soptmap.dto.request.SoptMapRequest.Validatable;
import org.springframework.stereotype.Component;

@Component
public class SoptMapRequestValidator {

	private static final int REQUIRED_TAGS_COUNT = 1;
	// http(s) 스킴 + 호스트(점 포함) + 공백 없는 나머지
	private static final Pattern URL_PATTERN = Pattern.compile("^https?://[^\\s/?#]+\\.[^\\s/?#]+(?:[/?#]\\S*)?$", Pattern.CASE_INSENSITIVE);

	public void validate(Validatable request) {
		validateTags(request);

		if (MapTag.containsAccommodation(request.getTags())) {
			validateAccommodation(request);
			return;
		}
		validateGeneralPlace(request);
	}

	private void validateTags(Validatable request) {
		if (request.getTags() == null || request.getTags().size() != REQUIRED_TAGS_COUNT) {
			throw new BadRequestException(ErrorStatus.INVALID_SOPT_MAP_TAG_COUNT.getErrorCode());
		}
	}

	private void validateAccommodation(Validatable request) {
		if (isBlank(request.getGoodPoint()) || isBlank(request.getBadPoint())) {
			throw new BadRequestException(ErrorStatus.MISSING_SOPT_MAP_ACCOMMODATION_REVIEW.getErrorCode());
		}
		if (isBlank(request.getReservationLink())) {
			throw new BadRequestException(ErrorStatus.MISSING_SOPT_MAP_RESERVATION_LINK.getErrorCode());
		}
		if (!isValidUrl(request.getReservationLink())) {
			throw new BadRequestException(ErrorStatus.INVALID_SOPT_MAP_LINK.getErrorCode());
		}
		// 숙박비 총액과 숙박 일수는 함께 입력하거나 함께 비워야 한다. (기능명세 2-05)
		if ((request.getTotalPrice() == null) != (request.getNights() == null)) {
			throw new BadRequestException(ErrorStatus.INVALID_SOPT_MAP_PRICE_PAIR.getErrorCode());
		}
	}

	private void validateGeneralPlace(Validatable request) {
		if (isBlank(request.getDescription())) {
			throw new BadRequestException(ErrorStatus.MISSING_SOPT_MAP_DESCRIPTION.getErrorCode());
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	/**
	 * URL 형식만 검증하고 도메인은 제한하지 않는다. (기능명세 2-08)
	 */
	private boolean isValidUrl(String value) {
		return URL_PATTERN.matcher(value.trim()).matches();
	}
}
