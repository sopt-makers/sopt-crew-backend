package org.sopt.makers.crew.main.external.juso.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 도로명주소 검색 API 결과 중 좌표제공 API 호출에 필요한 값
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JusoAddress(
	String roadAddr,       // 전체 도로명주소 (참고항목 포함, 예: "... 156-12 (서교동)")
	String roadAddrPart1,  // 도로명주소 (참고항목 제외, 예: "... 156-12")
	String admCd,      // 행정구역코드
	String rnMgtSn,    // 도로명코드
	String udrtYn,     // 지하여부
	String buldMnnm,   // 건물본번
	String buldSlno    // 건물부번
) {

	/**
	 * 저장/표시용 도로명주소. 참고항목(괄호 속 동 이름 등)을 뺀 주소를 우선 사용한다.
	 */
	public String normalizedAddress() {
		if (roadAddrPart1 != null && !roadAddrPart1.isBlank()) {
			return roadAddrPart1.trim();
		}
		return roadAddr;
	}
}
