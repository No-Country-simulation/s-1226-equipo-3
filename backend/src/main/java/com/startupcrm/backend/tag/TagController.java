package com.startupcrm.backend.tag;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.tag.dto.TagCreateRequest;
import com.startupcrm.backend.tag.dto.TagResponse;
import com.startupcrm.backend.tag.dto.TagUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tags")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Tags")
@SecurityRequirement(name = "bearerAuth")
public class TagController {

	private final TagService service;

	public TagController(TagService service) {
		this.service = service;
	}

	@GetMapping
	@Operation(summary = "Lista etiquetas de la empresa")
	public PageResponse<TagResponse> list(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return service.list(principal.companyId(), q, page, size);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Crea una etiqueta (ADMIN)")
	public TagResponse create(
			@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody TagCreateRequest request) {
		return service.create(principal.companyId(), request);
	}

	@PatchMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Actualiza una etiqueta (ADMIN)")
	public TagResponse update(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody TagUpdateRequest request) {
		return service.update(principal.companyId(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Elimina una etiqueta y sus asociaciones (ADMIN)")
	public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
		service.delete(principal.companyId(), id);
	}
}
