package org.sopt.makers.crew.main.soptmap.service.dto;

import java.util.List;

import org.sopt.makers.crew.main.entity.soptmap.MapTag;

/**
 * 솝맵 등록/수정 시 공통으로 저장되는 장소 정보
 */
public interface SoptMapContent {

	String getPlaceName();

	List<MapTag> getTags();

	String getDescription();

	String getGoodPoint();

	String getBadPoint();

	Integer getCapacity();

	Long getTotalPrice();

	Integer getNights();

	String getReservationLink();

	String getRoadAddress();

	String getDetailAddress();

	String getKakaoPlaceName();

	String getNaverLink();

	String getKakaoLink();
}
