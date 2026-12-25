package com.startupcrm.backend.tag;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {

	Page<Tag> findByCompanyId(Long companyId, Pageable pageable);

	Page<Tag> findByCompanyIdAndNameContainingIgnoreCase(Long companyId, String name, Pageable pageable);

	List<Tag> findByCompanyIdAndIdIn(Long companyId, List<Long> ids);

	Optional<Tag> findByIdAndCompanyId(Long id, Long companyId);

	boolean existsByCompanyIdAndNameIgnoreCase(Long companyId, String name);

	boolean existsByCompanyIdAndNameIgnoreCaseAndIdNot(Long companyId, String name, Long id);
}
