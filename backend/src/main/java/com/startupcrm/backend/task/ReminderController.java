package com.startupcrm.backend.task;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.task.dto.TaskResponse;

@RestController
@RequestMapping("/api/v1/reminders")
public class ReminderController {
	private final TaskService service;

	public ReminderController(TaskService service) {
		this.service = service;
	}

	@GetMapping("/due")
	public List<TaskResponse> due(@AuthenticationPrincipal UserPrincipal principal) {
		return service.dueReminders(principal.companyId());
	}

	@PostMapping("/dispatch")
	public java.util.Map<String, Integer> dispatch(@AuthenticationPrincipal UserPrincipal principal) {
		int processed = service.dueReminders(principal.companyId()).size();
		return java.util.Map.of("processed", processed, "failed", 0);
	}
}
