package org.sopt.makers.crew.main.soptmap.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.sopt.makers.crew.main.entity.soptmap.SubwayStation;
import org.sopt.makers.crew.main.entity.soptmap.repository.SubwayStationRepository;
import org.sopt.makers.crew.main.soptmap.service.dto.SubwayStationDto;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SubwayStationManager {

	private final SubwayStationRepository subwayStationRepository;

	public List<SubwayStationDto> findByKeywords(String keyword) {
		return subwayStationRepository.searchByKeyword(keyword)
			.stream().map(SubwayStation::toDto).toList();
	}

	public List<SubwayStation> searchByKeyword(String keyword) {
		return subwayStationRepository.searchByKeyword(keyword);
	}

	public Map<Long, String> findByIds(List<Long> stationIds) {
		return subwayStationRepository.findAllByIdIn(stationIds).stream()
			.collect(Collectors.toMap(
				SubwayStation::getId,
				SubwayStation::getName));
	}
}
