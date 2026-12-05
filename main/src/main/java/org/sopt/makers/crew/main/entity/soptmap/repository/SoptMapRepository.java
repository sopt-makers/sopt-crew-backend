package org.sopt.makers.crew.main.entity.soptmap.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.sopt.makers.crew.main.entity.soptmap.SoptMap;
import org.sopt.makers.crew.main.entity.soptmap.repository.querydsl.SoptMapQueryRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface SoptMapRepository extends JpaRepository<SoptMap, Long>, SoptMapQueryRepository {
	boolean existsByPlaceName(String placeName);

	boolean existsByCreatorId(Long creatorId);

	@Query(value = """
		select * from sopt_map
		where "createdTimestamp" >= :startDate and "createdTimestamp" <= :endDate
		order by id asc
		""", nativeQuery = true)
	List<SoptMap> findFirstEventSoptMaps(LocalDateTime startDate, LocalDateTime endDate);

	boolean existsSoptMapByCreatorIdAndId(Long userId, Long id);

	/**
	 * 좌표 보완 대상 (afterId 이후부터 id 오름차순)
	 */
	List<SoptMap> findAllByRoadAddressIsNotNullAndLatitudeIsNullAndIdGreaterThanOrderByIdAsc(Long afterId,
		Pageable pageable);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from SoptMap s where s.id = :id")
	Optional<SoptMap> findByIdForUpdate(Long id);
}
