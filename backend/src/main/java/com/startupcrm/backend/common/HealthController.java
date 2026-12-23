package com.startupcrm.backend.common;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

	@GetMapping({ "/health", "/api/v1/health" })
	public Map<String, Object> health() {
		return Map.of(
				"status", "ok",
				"service", "startup-crm-backend");
	}
}
