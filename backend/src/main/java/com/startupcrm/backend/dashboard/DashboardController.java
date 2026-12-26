package com.startupcrm.backend.dashboard;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.startupcrm.backend.auth.UserPrincipal;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
	private final DashboardService service;

	public DashboardController(DashboardService service) {
		this.service = service;
	}

	@GetMapping("/summary")
	public DashboardSummary summary(@AuthenticationPrincipal UserPrincipal principal) {
		return service.summary(principal.companyId());
	}

	@GetMapping("/funnel")
	public List<FunnelCount> funnel(@AuthenticationPrincipal UserPrincipal principal) {
		return service.funnel(principal.companyId());
	}
}
