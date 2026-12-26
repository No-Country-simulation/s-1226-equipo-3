package com.startupcrm.backend.export;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.startupcrm.backend.auth.UserPrincipal;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.contact.ContactTag;
import com.startupcrm.backend.contact.ContactTagRepository;

@RestController
@RequestMapping("/api/v1/exports")
public class ContactExportController {
	private final ContactRepository contacts;
	private final ContactTagRepository contactTags;

	public ContactExportController(ContactRepository contacts, ContactTagRepository contactTags) {
		this.contacts = contacts;
		this.contactTags = contactTags;
	}

	@GetMapping("/contacts")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<byte[]> contacts(@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "csv") String format) {
		if (!"csv".equalsIgnoreCase(format)) {
			throw new com.startupcrm.backend.common.exception.InvalidRequestException("Unsupported export format");
		}
		List<Contact> rows = contacts.findByCompanyIdAndDeletedAtIsNull(principal.companyId());
		Map<Long, String> tagsByContact = rows.isEmpty() ? Map.of() : contactTags
				.findByContactIdIn(rows.stream().map(Contact::getId).toList()).stream()
				.collect(Collectors.groupingBy(ContactTag::getContactId,
						Collectors.mapping(tag -> tag.getTag().getName(), Collectors.joining("; "))));
		StringBuilder csv = new StringBuilder("id,fullName,type,email,phone,company,stage,commercialStatus,assignedTo,tags,createdAt\n");
		for (Contact contact : rows) {
			csv.append(String.join(",",
					String.valueOf(contact.getId()),
					safe(contact.getFirstName() + (contact.getLastName() == null ? "" : " " + contact.getLastName())),
					contact.getType().name(),
					safe(contact.getEmail()),
					safe(contact.getPhone()),
					safe(contact.getCompanyName()),
					safe(contact.getStage().getName()),
					safe(contact.getStage().getName()),
					contact.getAssignedTo() == null ? "" : safe(contact.getAssignedTo().getFullName()),
					safe(tagsByContact.get(contact.getId())),
					contact.getCreatedAt() == null ? "" : contact.getCreatedAt().toString())).append('\n');
		}
		String filename = "contacts-" + LocalDate.now() + ".csv";
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
				.contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
				.body(csv.toString().getBytes(StandardCharsets.UTF_8));
	}

	private String safe(String value) {
		if (value == null) return "";
		String trimmed = value.trim();
		if (!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0)) >= 0) trimmed = "'" + trimmed;
		return "\"" + trimmed.replace("\"", "\"\"") + "\"";
	}
}
