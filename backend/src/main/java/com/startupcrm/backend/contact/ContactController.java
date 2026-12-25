package com.startupcrm.backend.contact;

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
import com.startupcrm.backend.contact.dto.ContactCreateRequest;
import com.startupcrm.backend.contact.dto.ContactResponse;
import com.startupcrm.backend.contact.dto.ContactTagsRequest;
import com.startupcrm.backend.contact.dto.ContactUpdateRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contacts")
@Tag(name = "Contacts")
@SecurityRequirement(name = "bearerAuth")
public class ContactController {

	private final ContactService service;

	public ContactController(ContactService service) {
		this.service = service;
	}

	@GetMapping
	@Operation(summary = "Lista contactos con filtros combinables y paginación")
	public PageResponse<ContactResponse> list(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(required = false) String q,
			@RequestParam(required = false) ContactType type,
			@RequestParam(required = false) Long stageId,
			@RequestParam(required = false) Long tagId,
			@RequestParam(required = false) Long assignedTo,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "createdAt,desc") String sort) {
		return service.list(
				principal.companyId(),
				q,
				type,
				stageId,
				assignedTo,
				tagId,
				sort,
				page,
				size);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Crea un contacto en la empresa")
	public ContactResponse create(
			@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody ContactCreateRequest request) {
		return service.create(principal.companyId(), request);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtiene un contacto por id")
	public ContactResponse get(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id) {
		return service.get(principal.companyId(), id);
	}

	@PatchMapping("/{id}")
	@Operation(summary = "Actualiza parcialmente un contacto")
	public ContactResponse update(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody ContactUpdateRequest request) {
		return service.update(principal.companyId(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Borrado lógico de un contacto (ADMIN)")
	public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
		service.delete(principal.companyId(), id);
	}

	@PostMapping("/{id}/tags")
	@Operation(summary = "Añade etiquetas a un contacto (idempotente)")
	public ContactResponse addTags(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody ContactTagsRequest request) {
		return service.addTags(principal.companyId(), id, request.tagIds());
	}

	@DeleteMapping("/{id}/tags/{tagId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Quita una etiqueta de un contacto")
	public void removeTag(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@PathVariable Long tagId) {
		service.removeTag(principal.companyId(), id, tagId);
	}
}
