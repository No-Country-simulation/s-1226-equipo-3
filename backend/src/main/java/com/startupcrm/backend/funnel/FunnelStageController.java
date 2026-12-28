package com.startupcrm.backend.funnel;

import java.util.List;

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
import com.startupcrm.backend.funnel.dto.FunnelStageCreateRequest;
import com.startupcrm.backend.funnel.dto.FunnelStageResponse;
import com.startupcrm.backend.funnel.dto.FunnelStageUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/funnel-stages")
@Tag(name = "Funnel stages")
@SecurityRequirement(name = "bearerAuth")
public class FunnelStageController {

	private final FunnelStageService service;

	public FunnelStageController(FunnelStageService service) {
		this.service = service;
	}

	@GetMapping
	@Operation(summary = "Lista las etapas del funnel ordenadas por posición")
	public List<FunnelStageResponse> list(@AuthenticationPrincipal UserPrincipal principal) {
		return service.list(principal.companyId());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Crea una etapa del funnel (ADMIN)")
	public FunnelStageResponse create(
			@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody FunnelStageCreateRequest request) {
		return service.create(principal.companyId(), request);
	}

	@PatchMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Actualiza una etapa del funnel (ADMIN)")
	public FunnelStageResponse update(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody FunnelStageUpdateRequest request,
			@RequestParam(required = false) Long moveContactsToStageId) {
		return service.update(principal.companyId(), id, request, moveContactsToStageId);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Elimina una etapa del funnel; requiere destino si tiene contactos (ADMIN)")
	public void delete(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@RequestParam(required = false) Long moveContactsToStageId) {
		service.delete(principal.companyId(), id, moveContactsToStageId);
	}
}
