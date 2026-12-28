package com.startupcrm.backend.savedview;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.startupcrm.backend.common.exception.ConflictException;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.savedview.dto.SavedViewCreateRequest;
import com.startupcrm.backend.savedview.dto.SavedViewResponse;
import com.startupcrm.backend.user.UserRepository;

@Service
public class SavedViewService {
	private final SavedViewRepository views;
	private final CompanyRepository companies;
	private final UserRepository users;
	private final ObjectMapper objectMapper;

	public SavedViewService(
			SavedViewRepository views,
			CompanyRepository companies,
			UserRepository users,
			ObjectMapper objectMapper) {
		this.views = views;
		this.companies = companies;
		this.users = users;
		this.objectMapper = objectMapper;
	}

	@Transactional(readOnly = true)
	public List<SavedViewResponse> list(Long companyId, Long userId, SavedViewModule module) {
		return views.findByCompanyIdAndModuleOrderByNameAsc(companyId, module).stream()
				.filter(view -> view.isShared() || view.getUser().getId().equals(userId))
				.map(view -> SavedViewResponse.from(view, readFilters(view.getFilters()))).toList();
	}

	@Transactional
	public SavedViewResponse create(Long companyId, Long userId, SavedViewCreateRequest request) {
		boolean duplicate = views.findByCompanyIdAndModuleOrderByNameAsc(companyId, request.module()).stream()
				.anyMatch(view -> view.getUser().getId().equals(userId) && view.getName().equalsIgnoreCase(request.name().trim()));
		if (duplicate) throw new ConflictException("Saved view name already exists");
		SavedView view = new SavedView();
		view.setCompany(companies.findById(companyId).orElseThrow(() -> new ResourceNotFoundException("Company not found")));
		view.setUser(users.findByIdAndCompanyId(userId, companyId).orElseThrow(() -> new ResourceNotFoundException("User not found")));
		view.setName(request.name().trim());
		view.setModule(request.module());
		view.setFilters(writeFilters(request.filters()));
		view.setShared(request.isShared());
		return SavedViewResponse.from(views.save(view), request.filters());
	}

	private Map<String, Object> readFilters(String filters) {
		return objectMapper.readValue(filters, new TypeReference<>() {});
	}

	private String writeFilters(Map<String, Object> filters) {
		return objectMapper.writeValueAsString(filters);
	}
}
