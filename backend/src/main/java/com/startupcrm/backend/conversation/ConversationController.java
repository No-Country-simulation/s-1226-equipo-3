package com.startupcrm.backend.conversation;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import com.startupcrm.backend.conversation.dto.ConversationCreateRequest;
import com.startupcrm.backend.conversation.dto.ConversationResponse;
import com.startupcrm.backend.conversation.dto.ConversationUpdateRequest;
import com.startupcrm.backend.conversation.dto.MessageResponse;
import com.startupcrm.backend.conversation.dto.MessageSendRequest;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/conversations")
@Tag(name = "Conversations")
@SecurityRequirement(name = "bearerAuth")
public class ConversationController {
	private final ConversationService service;

	public ConversationController(ConversationService service) {
		this.service = service;
	}

	@GetMapping
	public PageResponse<ConversationResponse> list(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(required = false) Channel channel,
			@RequestParam(required = false) ConversationStatus status,
			@RequestParam(required = false) Long assignedTo,
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return service.list(principal.companyId(), channel, status, assignedTo, q, page, size);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ConversationResponse create(
			@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody ConversationCreateRequest request) {
		return service.create(principal.companyId(), request);
	}

	@GetMapping("/{id}")
	public ConversationResponse get(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
		return service.get(principal.companyId(), id);
	}

	@PatchMapping("/{id}")
	public ConversationResponse update(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody ConversationUpdateRequest request) {
		return service.update(principal.companyId(), id, request);
	}

	@GetMapping("/{id}/messages")
	public PageResponse<MessageResponse> messages(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return service.messages(principal.companyId(), id, page, size);
	}

	@PostMapping("/{id}/messages")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public MessageResponse send(
			@AuthenticationPrincipal UserPrincipal principal,
			@PathVariable Long id,
			@Valid @RequestBody MessageSendRequest request) {
		return service.send(principal.companyId(), id, principal.id(), request);
	}
}
