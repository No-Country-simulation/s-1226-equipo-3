package com.startupcrm.backend.tag;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.common.exception.ConflictException;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.contact.ContactTagRepository;
import com.startupcrm.backend.tag.dto.TagCreateRequest;
import com.startupcrm.backend.tag.dto.TagResponse;
import com.startupcrm.backend.tag.dto.TagUpdateRequest;

@Service
public class TagService {

	private static final String DEFAULT_COLOR = "#2563EB";

	private final TagRepository tags;
	private final CompanyRepository companies;
	private final ContactTagRepository contactTags;

	public TagService(
			TagRepository tags,
			CompanyRepository companies,
			ContactTagRepository contactTags) {
		this.tags = tags;
		this.companies = companies;
		this.contactTags = contactTags;
	}

	@Transactional(readOnly = true)
	public PageResponse<TagResponse> list(Long companyId, String q, int page, int size) {
		int safePage = Math.max(page, 0);
		int safeSize = Math.min(Math.max(size, 1), 100);
		Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("name").ascending());

		Page<Tag> result = q == null || q.isBlank()
				? tags.findByCompanyId(companyId, pageable)
				: tags.findByCompanyIdAndNameContainingIgnoreCase(companyId, q.trim(), pageable);

		return PageResponse.from(result.map(TagResponse::from));
	}

	@Transactional
	public TagResponse create(Long companyId, TagCreateRequest request) {
		String name = request.name().trim();
		ensureUniqueName(companyId, name, null);

		Company company = companies.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Company not found"));

		Tag tag = new Tag();
		tag.setCompany(company);
		tag.setName(name);
		tag.setColor(request.color() == null || request.color().isBlank()
				? DEFAULT_COLOR
				: request.color());

		return TagResponse.from(tags.save(tag));
	}

	@Transactional
	public TagResponse update(Long companyId, Long tagId, TagUpdateRequest request) {
		Tag tag = find(companyId, tagId);
		String name = request.name() == null ? tag.getName() : request.name().trim();
		ensureUniqueName(companyId, name, tagId);

		tag.setName(name);
		if (request.color() != null) {
			tag.setColor(request.color());
		}
		tags.save(tag);

		return TagResponse.from(tag);
	}

	@Transactional
	public void delete(Long companyId, Long tagId) {
		Tag tag = find(companyId, tagId);
		contactTags.deleteByTagId(tagId);
		contactTags.flush();
		tags.delete(tag);
	}

	private Tag find(Long companyId, Long tagId) {
		return tags.findByIdAndCompanyId(tagId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
	}

	private void ensureUniqueName(Long companyId, String name, Long excludeId) {
		boolean exists = excludeId == null
				? tags.existsByCompanyIdAndNameIgnoreCase(companyId, name)
				: tags.existsByCompanyIdAndNameIgnoreCaseAndIdNot(companyId, name, excludeId);
		if (exists) {
			throw new ConflictException("Tag name already exists in this company");
		}
	}
}
