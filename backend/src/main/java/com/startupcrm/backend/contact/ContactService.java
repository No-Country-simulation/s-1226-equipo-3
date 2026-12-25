package com.startupcrm.backend.contact;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.common.exception.ConflictException;
import com.startupcrm.backend.common.exception.InvalidRequestException;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.contact.dto.ContactCreateRequest;
import com.startupcrm.backend.contact.dto.ContactResponse;
import com.startupcrm.backend.contact.dto.ContactUpdateRequest;
import com.startupcrm.backend.contact.dto.TagSummary;
import com.startupcrm.backend.funnel.FunnelStage;
import com.startupcrm.backend.funnel.FunnelStageRepository;
import com.startupcrm.backend.tag.Tag;
import com.startupcrm.backend.tag.TagRepository;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

@Service
public class ContactService {

	private static final Map<String, String> SORT_PROPERTIES = Map.ofEntries(
			Map.entry("id", "id"),
			Map.entry("createdAt", "createdAt"),
			Map.entry("updatedAt", "updatedAt"),
			Map.entry("firstName", "firstName"),
			Map.entry("lastName", "lastName"),
			Map.entry("email", "email"),
			Map.entry("lastInteractionAt", "lastInteractionAt"));

	private final ContactRepository contacts;
	private final ContactTagRepository contactTags;
	private final CompanyRepository companies;
	private final FunnelStageRepository stages;
	private final TagRepository tags;
	private final UserRepository users;

	public ContactService(
			ContactRepository contacts,
			ContactTagRepository contactTags,
			CompanyRepository companies,
			FunnelStageRepository stages,
			TagRepository tags,
			UserRepository users) {
		this.contacts = contacts;
		this.contactTags = contactTags;
		this.companies = companies;
		this.stages = stages;
		this.tags = tags;
		this.users = users;
	}

	@Transactional(readOnly = true)
	public PageResponse<ContactResponse> list(
			Long companyId,
			String q,
			ContactType type,
			Long stageId,
			Long assignedTo,
			Long tagId,
			String sort,
			int page,
			int size) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize, parseSort(sort));

		Page<Contact> result = contacts.search(
				companyId,
				q == null || q.isBlank() ? "" : q.trim(),
				type,
				stageId,
				assignedTo,
				tagId,
				pageable);

		Map<Long, List<TagSummary>> tagsByContact = tagsByContact(
				result.getContent().stream().map(Contact::getId).toList());
		return PageResponse.from(result.map(contact ->
				ContactResponse.from(contact, tagsByContact.getOrDefault(contact.getId(), List.of()))));
	}

	@Transactional(readOnly = true)
	public ContactResponse get(Long companyId, Long contactId) {
		Contact contact = find(companyId, contactId);
		return ContactResponse.from(contact, tagsByContact(List.of(contactId)).getOrDefault(contactId, List.of()));
	}

	@Transactional
	public ContactResponse create(Long companyId, ContactCreateRequest request) {
		String email = normalizeEmail(request.email());
		String phone = request.phone() == null || request.phone().isBlank() ? null : request.phone().trim();
		ensureUniqueEmail(companyId, email, null);
		ensureUniquePhone(companyId, phone, null);

		Company company = companies.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Company not found"));
		FunnelStage stage = activeStage(companyId, request.stageId());
		User assignedTo = request.assignedToUserId() == null
				? null
				: assignedUser(companyId, request.assignedToUserId());
		List<Tag> selectedTags = resolveTags(companyId, request.tagIds());

		Contact contact = new Contact();
		contact.setCompany(company);
		contact.setFirstName(request.firstName().trim());
		contact.setLastName(request.lastName() == null || request.lastName().isBlank()
				? null
				: request.lastName().trim());
		contact.setEmail(email);
		contact.setPhone(phone);
		contact.setCompanyName(request.company() == null || request.company().isBlank()
				? null
				: request.company().trim());
		contact.setNotes(request.notes());
		contact.setType(request.type());
		contact.setStage(stage);
		contact.setAssignedTo(assignedTo);

		contact = contacts.save(contact);
		saveTags(contact, selectedTags);

		return ContactResponse.from(contact, selectedTags.stream().map(TagSummary::from).toList());
	}

	@Transactional
	public ContactResponse update(Long companyId, Long contactId, ContactUpdateRequest request) {
		Contact contact = find(companyId, contactId);

		if (request.firstName() != null) {
			contact.setFirstName(request.firstName().trim());
		}
		if (request.lastName() != null) {
			contact.setLastName(request.lastName().isBlank() ? null : request.lastName().trim());
		}
		if (request.email() != null) {
			String email = normalizeEmail(request.email());
			ensureUniqueEmail(companyId, email, contactId);
			contact.setEmail(email);
		}
		if (request.phone() != null) {
			String phone = request.phone().isBlank() ? null : request.phone().trim();
			ensureUniquePhone(companyId, phone, contactId);
			contact.setPhone(phone);
		}
		if (request.company() != null) {
			contact.setCompanyName(request.company().isBlank() ? null : request.company().trim());
		}
		if (request.notes() != null) {
			contact.setNotes(request.notes());
		}
		if (request.type() != null) {
			contact.setType(request.type());
		}
		if (request.stageId() != null) {
			contact.setStage(activeStage(companyId, request.stageId()));
		}
		if (request.assignedToUserId() != null) {
			contact.setAssignedTo(assignedUser(companyId, request.assignedToUserId()));
		}

		List<TagSummary> responseTags = tagsByContact(List.of(contactId)).getOrDefault(contactId, List.of());
		if (request.tagIds() != null) {
			List<Tag> selectedTags = resolveTags(companyId, request.tagIds());
			contactTags.deleteByContactId(contactId);
			contactTags.flush();
			saveTags(contact, selectedTags);
			responseTags = selectedTags.stream().map(TagSummary::from).toList();
		}

		contact = contacts.save(contact);
		return ContactResponse.from(contact, responseTags);
	}

	@Transactional
	public void delete(Long companyId, Long contactId) {
		Contact contact = find(companyId, contactId);
		contact.setDeletedAt(OffsetDateTime.now());
		contacts.save(contact);
	}

	@Transactional
	public ContactResponse addTags(Long companyId, Long contactId, List<Long> tagIds) {
		Contact contact = find(companyId, contactId);
		List<Tag> selectedTags = resolveTags(companyId, tagIds);

		for (Tag tag : selectedTags) {
			ContactTagId id = new ContactTagId(contactId, tag.getId());
			if (!contactTags.existsById(id)) {
				contactTags.save(new ContactTag(contact, tag));
			}
		}

		List<ContactTag> associations = contactTags.findByContactIdIn(List.of(contactId));
		List<TagSummary> responseTags = associations.stream()
				.map(association -> TagSummary.from(association.getTag()))
				.toList();
		return ContactResponse.from(contact, responseTags);
	}

	@Transactional
	public void removeTag(Long companyId, Long contactId, Long tagId) {
		find(companyId, contactId);
		tags.findByIdAndCompanyId(tagId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
		contactTags.deleteByContactIdAndTagId(contactId, tagId);
	}

	private Contact find(Long companyId, Long contactId) {
		return contacts.findByIdAndCompanyIdAndDeletedAtIsNull(contactId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
	}

	private String normalizeEmail(String email) {
		return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
	}

	private void ensureUniqueEmail(Long companyId, String email, Long excludeId) {
		if (email == null) {
			return;
		}
		boolean exists = excludeId == null
				? contacts.existsByCompanyIdAndEmailIgnoreCaseAndDeletedAtIsNull(companyId, email)
				: contacts.existsByCompanyIdAndEmailIgnoreCaseAndDeletedAtIsNullAndIdNot(companyId, email, excludeId);
		if (exists) {
			throw new ConflictException("Email already registered in this company");
		}
	}

	private void ensureUniquePhone(Long companyId, String phone, Long excludeId) {
		if (phone == null) {
			return;
		}
		boolean exists = excludeId == null
				? contacts.existsByCompanyIdAndPhoneAndDeletedAtIsNull(companyId, phone)
				: contacts.existsByCompanyIdAndPhoneAndDeletedAtIsNullAndIdNot(companyId, phone, excludeId);
		if (exists) {
			throw new ConflictException("Phone already registered in this company");
		}
	}

	private FunnelStage activeStage(Long companyId, Long stageId) {
		FunnelStage stage = stages.findByIdAndCompanyId(stageId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Funnel stage not found"));
		if (!stage.isActive()) {
			throw new ConflictException("Funnel stage is inactive");
		}
		return stage;
	}

	private User assignedUser(Long companyId, Long userId) {
		return users.findByIdAndCompanyId(userId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
	}

	private List<Tag> resolveTags(Long companyId, List<Long> tagIds) {
		if (tagIds == null || tagIds.isEmpty()) {
			return List.of();
		}
		List<Long> distinctIds = tagIds.stream().distinct().toList();
		List<Tag> found = tags.findByCompanyIdAndIdIn(companyId, distinctIds);
		if (found.size() != distinctIds.size()) {
			throw new ResourceNotFoundException("Tag not found");
		}
		return found;
	}

	private void saveTags(Contact contact, List<Tag> selectedTags) {
		if (!selectedTags.isEmpty()) {
			contactTags.saveAll(selectedTags.stream()
					.map(tag -> new ContactTag(contact, tag))
					.toList());
		}
	}

	private Map<Long, List<TagSummary>> tagsByContact(List<Long> ids) {
		Map<Long, List<TagSummary>> result = new HashMap<>();
		if (ids.isEmpty()) {
			return result;
		}
		ids.forEach(id -> result.put(id, new ArrayList<>()));
		contactTags.findByContactIdIn(ids).forEach(association ->
				result.get(association.getContactId()).add(TagSummary.from(association.getTag())));
		return result;
	}

	private Sort parseSort(String sort) {
		if (sort == null || sort.isBlank()) {
			return Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));
		}
		String[] parts = sort.split(",");
		if (parts.length > 2) {
			throw new InvalidRequestException("Invalid sort format");
		}
		String property = SORT_PROPERTIES.get(parts[0].trim());
		if (property == null) {
			throw new InvalidRequestException("Unsupported sort field: " + parts[0]);
		}
		Direction direction = Direction.ASC;
		if (parts.length == 2) {
			try {
				direction = Direction.fromString(parts[1].trim());
			} catch (IllegalArgumentException exception) {
				throw new InvalidRequestException("Unsupported sort direction: " + parts[1]);
			}
		}
		return Sort.by(new Sort.Order(direction, property), Sort.Order.asc("id"));
	}
}
