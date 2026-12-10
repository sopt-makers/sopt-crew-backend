package org.sopt.makers.crew.main.global.exception;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public enum ErrorStatus {
	/**
	 * 204 NO_CONTENT
	 */
	NO_CONTENT_EXCEPTION("참여한 모임이 없습니다."),

	/**
	 * 400 BAD_REQUEST - 비즈니스 로직 관련 에러
	 */
	VALIDATION_EXCEPTION("CF-001"),
	VALIDATION_REQUEST_MISSING_EXCEPTION("요청값이 입력되지 않았습니다."),
	INVALID_INPUT_VALUE_FILTER("요청값 또는 토큰이 올바르지 않습니다."),
	FULL_MEETING_CAPACITY("정원이 꽉 찼습니다."),
	ALREADY_APPLIED_MEETING("이미 지원한 모임입니다."),
	ALREADY_REPORTED_COMMENT("이미 신고한 댓글입니다."),
	ALREADY_REPORTED_POST("이미 신고한 게시글입니다."),
	ALREADY_REPORTED_MEETING_DEMAND("이미 신고한 모임 수요입니다."),
	ENDED_DINING("종료된 회식입니다."),
	ALREADY_CLOSED_DINING_ROUND("이미 마감된 회차입니다."),
	ALREADY_REQUESTED_DINING_PAYER("이미 결제자 요청을 했습니다."),
	NOT_APPROVED_DINING_PAYER("승인된 공동 결제자가 아닙니다."),
	CANNOT_REQUEST_DINING_PAYER_AS_LEADER("개설자는 공동 결제자를 요청할 수 없습니다."),
	NOT_PENDING_DINING_PAYER("승인 대기 중인 결제자 요청이 없습니다."),
	PAST_DINING_DATE("지난 날짜로 회식을 등록할 수 없습니다."),
	INVALID_DINING_MAP_LINK("네이버지도 또는 카카오맵 링크만 등록할 수 있습니다."),
	CANNOT_DELETE_DINING_WITH_CLOSED_ROUND("마감된 회차가 있는 회식은 삭제할 수 없습니다."),
	CANNOT_DELETE_CLOSED_DINING_ROUND("마감된 회차는 삭제할 수 없습니다."),
	ALREADY_ATTENDED_DINING_ROUND("이미 참석 중인 회차입니다."),
	CANNOT_DELETE_FIRST_DINING_ROUND("1차는 회식 삭제로만 삭제할 수 있습니다."),
	ALREADY_REPORTED_MEETING_DEMAND_COMMENT("이미 신고한 모임 수요 댓글입니다."),
	NOT_IN_APPLY_PERIOD("모임 지원 기간이 아닙니다."),
	INVALID_MEETING_CATEGORY("유효하지 않은 모임 카테고리입니다."),
	MISSING_GENERATION_PART("내 프로필에서 기수/파트 정보를 입력해주세요."),
	NOT_ACTIVE_GENERATION("활동 기수가 아닙니다."),
	NOT_TARGET_PART("지원 가능한 파트가 아닙니다."),
	NOT_FOUND_APPLY("신청상태가 아닌 모임입니다."),
	ALREADY_PROCESSED_APPLY("이미 해당 상태로 처리된 신청 정보입니다."),
	MAX_IMAGE_UPLOAD_EXCEEDED("이미지는 최대 10개까지만 업로드 가능합니다."),
	LEADER_CANNOT_APPLY("모임장은 신청할 수 없습니다."),
	CO_LEADER_CANNOT_APPLY("공동 모임장은 신청할 수 없습니다."),
	LEADER_CANNOT_BE_CO_LEADER_APPLY("모임장은 공동 모임장이 될 수 없습니다."),
	NOT_ALLOW_MEETING_APPLY("허용되지 않는 모임 신청입니다."),
	OPENED_MEETING_DEMAND("이미 개설 완료된 모임 수요입니다."),
	WRITER_CANNOT_WAIT_MEETING_DEMAND("본인이 작성한 모임 수요에는 기다려요를 누를 수 없습니다."),
	IO_EXCEPTION("파일 입출력 오류가 발생했습니다."),
	INVALID_WELCOME_MESSAGE_TYPE("유효하지 않은 환영 메시지 타입입니다."),
	INVALID_MEETING_KEYWORD_TYPE("유효하지 않은 모임 키워드 타입입니다."),
	INVALID_MEETING_KEYWORD_SIZE("모임 키워드는 최소 1개 이상, 최대 2개까지 선택해야 합니다."),
	DUPLICATE_SOPT_MAP_PLACE("이미 등록된 장소입니다."),
	INVALID_SUBWAY_STATION_COUNT("요청한 지하철역 개수와 조회된 지하철역 개수가 일치하지 않습니다."),
	INVALID_SOPT_MAP_TAG_COUNT("장소 태그는 1개만 선택할 수 있습니다."),
	MISSING_SOPT_MAP_DESCRIPTION("한줄 소개를 입력해 주세요."),
	MISSING_SOPT_MAP_ACCOMMODATION_REVIEW("좋았어요와 아쉬웠어요를 입력해 주세요."),
	MISSING_SOPT_MAP_RESERVATION_LINK("예약 링크를 입력해 주세요."),
	INVALID_SOPT_MAP_PRICE_PAIR("숙박비와 숙박 일수를 함께 입력해 주세요."),
	INVALID_SOPT_MAP_LINK("올바른 링크를 입력해 주세요."),
	SOPT_MAP_CONCURRENT_UPDATE("다른 수정 요청과 충돌했습니다. 다시 시도해 주세요."),

	/**
	 * 400 BAD_REQUEST - 유효성 검사 관련 에러
	 */
	MISSING_REQUEST_PARAMETER("필수 요청 파라미터가 누락되었습니다."),
	METHOD_ARGUMENT_NOT_VALID("메서드 인자 유효성 검사가 실패했습니다."),
	ARGUMENT_TYPE_MISMATCH("인자 타입이 일치하지 않습니다."),
	MISSING_PATH_VARIABLE("필수 경로 변수가 누락되었습니다."),
	INVALID_ARGUMENT("잘못된 인자입니다."),
	CONSTRAINT_VIOLATION("제약 조건을 위반했습니다."),
	DATA_INTEGRITY_VIOLATION("데이터 무결성이 위반되었습니다."),
	MESSAGE_NOT_READABLE("읽을 수 없는 메시지 형식입니다."),
	INVALID_INPUT_VALUE("요청값이 올바르지 않습니다. : "),
	JWK_INVALID_FORMAT("JWK 형식이 잘못되어 공개키를 파싱할 수 없습니다."),

	/**
	 * 401 UNAUTHORIZED
	 */
	UNAUTHORIZED_TOKEN("유효하지 않은 토큰입니다."),
	UNAUTHORIZED_USER("존재하지 않거나 유효하지 않은 유저입니다."),
	UNAUTHORIZED_INVALID_KID("해당 kid에 대한 공개키를 찾을 수 없어 인증이 실패했습니다."),
	UNAUTHORIZED_INVALID_AUTH("유효하지 않은 인증 정보입니다."),
	JWT_MISSING_AUTH_HEADER("인증 헤더가 존재하지 않습니다."),
	JWT_PARSE_FAILED("잘못된 형식의 JWT입니다."),
	JWT_INVALID_CLAIMS("JWT의 클레임이 유효하지 않습니다."),
	JWT_VERIFICATION_FAILED("JWT 검증에 실패했습니다."),

	/**
	 * 403 FORBIDDEN
	 */
	FORBIDDEN_EXCEPTION("권한이 없습니다."),
	FORBIDDEN_SOPT_MAP_UPDATE("솝맵을 수정할 권한이 없습니다."),
	CAPTCHA_FAILED("보안 확인에 실패했습니다. 새로고침 후 다시 시도해주세요."),

	/**
	 * 404 NOT_FOUND
	 */
	NOT_FOUND_MEETING("모임이 없습니다."), // 예외 처리 NotFound로 수정 필요
	NOT_FOUND_POST("존재하지 않는 게시글입니다."), // 예외 처리 NotFound로 수정 필요
	NOT_FOUND_USER("존재하지 않는 유저입니다."), // 예외 처리 NotFound로 수정 필요
	NOT_FOUND_COMMENT("존재하지 않는 댓글입니다."), // 예외 처리 NotFound로 수정 필요
	NOT_FOUND_MEETING_DEMAND("존재하지 않는 모임 수요입니다."),
	NOT_FOUND_FLASH("번쩍 모임이 없습니다."), // 예외 처리 NotFound로 수정 필요
	NOT_FOUND_TAG("존재하지 않는 태그입니다."),
	NOT_FOUND_PROPERTY_KEY("프로퍼티 키가 존재하지 않습니다 해당 키 :  "),
	NOT_FOUND_PROPERTY_STRATEGY("적절한 프로퍼티 반환 전략을 찾을 수 없습니다"),
	NOT_FOUND_SOPT_MAP("존재하지 않는 솝맵입니다."),
	NOT_FOUND_SUBWAY_STATION("존재하지 않는 지하철역입니다."),
	NOT_FOUND_DINING("존재하지 않는 회식입니다."),
	NOT_FOUND_DINING_ATTENDANCE("존재하지 않는 회차 참석 기록입니다."),
	NOT_FOUND_DINING_ROUND("존재하지 않는 회차입니다."),

	/**
	 * 405 METHOD_NOT_ALLOWED
	 */
	METHOD_NOT_SUPPORTED("지원되지 않는 HTTP 메서드입니다."),
	TAG_NOT_FOUND_EXCEPTION("해당 태그를 찾을 수 없습니다."),

	/**
	 * 423 LOCKED
	 */
	LOCK_ACQUISITION_TIMEOUT("현재 요청이 처리 중입니다. 잠시 후 다시 시도해주세요."),

	/**
	 * 429 TOO_MANY_REQUESTS
	 */
	TOO_MANY_REQUESTS("요청이 너무 많습니다. 잠시 후 다시 시도해주세요."),

	/**
	 * 500 SERVER_ERROR
	 */
	NOTIFICATION_SERVER_ERROR("알림 서버에 에러가 발생했습니다."),
	CSV_ERROR("csv 처리 과정에 에러가 발생했습니다."),
	S3_STORAGE_ERROR("s3 스토리지에 에러가 발생했습니다."),
	EXTERNAL_SERVER_RESPONSE_ERROR("외부 서버 응답 오류"),
	EXTERNAL_SERVER_COMMUNICATION_ERROR("외부 서버 통신 실패"),
	JWK_FETCH_FAILED("JWK 서버로부터 키를 가져오지 못했습니다."),
	INTERNAL_SERVER_ERROR("예상치 못한 서버 에러가 발생했습니다.");

	private final String errorCode;

}
