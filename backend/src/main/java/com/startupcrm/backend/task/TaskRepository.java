package com.startupcrm.backend.task;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
	Page<Task> findByCompanyIdAndDeletedAtIsNull(Long companyId, Pageable pageable);
	Optional<Task> findByIdAndCompanyIdAndDeletedAtIsNull(Long id, Long companyId);
	List<Task> findByCompanyIdAndDeletedAtIsNullAndReminderAtLessThanEqualAndStatus(Long companyId, OffsetDateTime now, TaskStatus status);
}
