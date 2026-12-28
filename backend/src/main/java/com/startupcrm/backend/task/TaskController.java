package com.startupcrm.backend.task;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.task.dto.TaskCreateRequest;
import com.startupcrm.backend.task.dto.TaskResponse;
import com.startupcrm.backend.task.dto.TaskUpdateRequest;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tasks")
public class TaskController {
	private final TaskService service;

	public TaskController(TaskService service) {
		this.service = service;
	}

	@GetMapping
	public PageResponse<TaskResponse> list(@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Long assignedTo,
			@RequestParam(required = false) Long contactId,
			@RequestParam(required = false) String origin,
			@RequestParam(required = false) Boolean overdue,
			@RequestParam(required = false) String dueFrom,
			@RequestParam(required = false) String dueTo,
			@RequestParam(required = false) String q) {
		return service.list(principal.companyId(), page, size, status, assignedTo, contactId, origin, overdue, dueFrom,
				dueTo, q);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponse create(@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody TaskCreateRequest request) {
		return service.create(principal.companyId(), principal.id(), request);
	}

	@GetMapping("/reminder-check")
	public List<TaskResponse> dueReminders(@AuthenticationPrincipal UserPrincipal principal) {
		return service.dueReminders(principal.companyId());
	}

	@GetMapping("/summary")
	public com.startupcrm.backend.task.dto.TaskSummaryResponse taskSummary(@AuthenticationPrincipal UserPrincipal principal) {
		return service.summary(principal.companyId());
	}

	@GetMapping("/{id}")
	public TaskResponse get(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
		return service.get(principal.companyId(), id);
	}

	@PatchMapping("/{id}")
	public TaskResponse update(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id,
			@Valid @RequestBody TaskUpdateRequest request) {
		return service.update(principal.companyId(), id, request);
	}

	@PatchMapping("/{id}/complete")
	public TaskResponse complete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
		return service.complete(principal.companyId(), id);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
		service.delete(principal.companyId(), id);
	}
}
