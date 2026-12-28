package com.startupcrm.backend.savedview;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedViewRepository extends JpaRepository<SavedView, Long> {
	List<SavedView> findByCompanyIdAndModuleOrderByNameAsc(Long companyId, SavedViewModule module);
	Optional<SavedView> findByIdAndCompanyId(Long id, Long companyId);
}
