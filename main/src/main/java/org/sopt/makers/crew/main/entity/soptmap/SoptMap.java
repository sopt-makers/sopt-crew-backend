package org.sopt.makers.crew.main.entity.soptmap;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.sopt.makers.crew.main.entity.common.BaseTimeEntity;
import org.sopt.makers.crew.main.soptmap.service.dto.SoptMapContent;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "sopt_map")
public class SoptMap extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(columnDefinition = "jsonb", name = "nearby_station_ids")
	private List<Long> nearbyStationIds; // 주변 역 Id

	@Column(name = "place_name")
	private String placeName; // 장소명

	@Column(name = "description")
	private String description; // 한줄 소개

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "map_tags", columnDefinition = "jsonb")
	private List<MapTag> mapTags; // 지도 태그

	@Column(name = "naver_link")
	private String naverLink; // naverLink

	@Column(name = "kakao_link")
	private String kakaoLink; // kakaoLink

	@Column(name = "creator_id")
	private Long creatorId; // 작성자id

	@Column(name = "good_point", length = 80)
	private String goodPoint; // 좋았어요 (숙소)

	@Column(name = "bad_point", length = 80)
	private String badPoint; // 아쉬웠어요 (숙소)

	@Column(name = "capacity")
	private Integer capacity; // 실제 숙박 인원 (숙소)

	@Column(name = "total_price")
	private Long totalPrice; // 숙박비 총액 (숙소)

	@Column(name = "nights")
	private Integer nights; // 숙박 일수 (숙소)

	@Column(name = "reservation_link", length = 1000)
	private String reservationLink; // 예약 사이트 링크 (숙소)

	@Column(name = "road_address")
	private String roadAddress; // 도로명주소

	@Column(name = "detail_address", length = 100)
	private String detailAddress; // 상세주소

	@Column(name = "kakao_place_name", length = 100)
	private String kakaoPlaceName; // 장소 검색에서 선택한 장소명 (수정 화면 복원용)

	@Column(name = "latitude", precision = 10, scale = 7)
	private BigDecimal latitude; // 위도 (좌표 변환 실패/기존 데이터는 null)

	@Column(name = "longitude", precision = 10, scale = 7)
	private BigDecimal longitude; // 경도 (좌표 변환 실패/기존 데이터는 null)

	@Builder
	private SoptMap(String placeName, Long creatorId, String description, List<MapTag> mapTags, String naverLink,
		String kakaoLink, List<Long> nearbyStationIds) {
		this.placeName = placeName;
		this.creatorId = creatorId;
		this.description = description;
		this.mapTags = mapTags;
		this.naverLink = naverLink;
		this.kakaoLink = kakaoLink;
		this.nearbyStationIds = nearbyStationIds;
	}

	public static SoptMap create(Integer creatorId, SoptMapContent content) {
		SoptMap soptMap = SoptMap.builder()
			.creatorId(Long.valueOf(creatorId))
			.build();
		soptMap.applyContent(content);
		return soptMap;
	}

	/**
	 * 장소 정보를 수정한다. 위치(도로명주소, 좌표, 주변 역)는 updateLocation으로 별도 반영한다.
	 */
	public void update(SoptMapContent content) {
		applyContent(content);
	}

	/**
	 * 주소로 산출한 위치(정규화된 도로명주소, 좌표, 주변 지하철역)를 반영한다.
	 * 좌표 변환에 실패한 경우 latitude/longitude는 null, nearbyStationIds는 빈 목록이 된다.
	 */
	public void updateLocation(String roadAddress, BigDecimal latitude, BigDecimal longitude,
		List<Long> nearbyStationIds) {
		this.roadAddress = roadAddress;
		this.latitude = latitude;
		this.longitude = longitude;
		this.nearbyStationIds = nearbyStationIds;
	}

	public boolean isSameRoadAddress(String roadAddress) {
		return this.roadAddress != null && this.roadAddress.equals(roadAddress);
	}

	public boolean isAccommodation() {
		return MapTag.containsAccommodation(mapTags);
	}

	public boolean hasCoordinate() {
		return latitude != null && longitude != null;
	}

	/**
	 * 현재 카테고리에 해당하지 않는 입력값은 저장하지 않는다. (기능명세 2-11)
	 * - 숙소: 한줄 소개 제거
	 * - 숙소 외: 좋았어요/아쉬웠어요/수용 인원/가격/숙박 일수/예약 링크 제거
	 */
	private void applyContent(SoptMapContent content) {
		this.placeName = content.getPlaceName();
		this.mapTags = content.getTags();
		this.naverLink = content.getNaverLink();
		this.kakaoLink = content.getKakaoLink();
		this.detailAddress = content.getDetailAddress();
		this.kakaoPlaceName = content.getKakaoPlaceName();

		if (isAccommodation()) {
			this.description = null;
			this.goodPoint = content.getGoodPoint();
			this.badPoint = content.getBadPoint();
			this.capacity = content.getCapacity();
			this.totalPrice = content.getTotalPrice();
			this.nights = content.getNights();
			this.reservationLink = content.getReservationLink();
			return;
		}

		this.description = content.getDescription();
		this.goodPoint = null;
		this.badPoint = null;
		this.capacity = null;
		this.totalPrice = null;
		this.nights = null;
		this.reservationLink = null;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof SoptMap soptMap))
			return false;
		return this.getId() != null && this.getId().equals(soptMap.getId());
	}

	@Override
	public int hashCode() {
		return java.util.Objects.hash(this.getId());
	}
}
