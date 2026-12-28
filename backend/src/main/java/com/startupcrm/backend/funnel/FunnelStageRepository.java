package com.startupcrm.backend.funnel;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FunnelStageRepository extends JpaRepository<FunnelStage, Long> {

	List<FunnelStage> findByCompanyIdOrderByPositionAsc(Long companyId);

	Optional<FunnelStage> findByIdAndCompanyId(Long id, Long companyId);

	boolean existsByCompanyIdAndNameIgnoreCase(Long companyId, String name);

	boolean existsByCompanyIdAndNameIgnoreCaseAndIdNot(Long companyId, String name, Long id);

	boolean existsByCompanyIdAndPosition(Long companyId, int position);

	boolean existsByCompanyIdAndPositionAndIdNot(Long companyId, int position, Long id);
}
