package com.startupcrm.backend.savedview;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.savedview.dto.SavedViewCreateRequest;
import com.startupcrm.backend.savedview.dto.SavedViewResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/saved-views")
public class SavedViewController {
	private final SavedViewService service;

	public SavedViewController(SavedViewService service) {
		this.service = service;
	}

	@GetMapping
	public List<SavedViewResponse> list(@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "CONTACTS") SavedViewModule module) {
		return service.list(principal.companyId(), principal.id(), module);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public SavedViewResponse create(@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody SavedViewCreateRequest request) {
		return service.create(principal.companyId(), principal.id(), request);
	}
}
