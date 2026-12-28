package com.startupcrm.backend.funnel;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.common.exception.ConflictException;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.funnel.dto.FunnelStageCreateRequest;
import com.startupcrm.backend.funnel.dto.FunnelStageResponse;
import com.startupcrm.backend.funnel.dto.FunnelStageUpdateRequest;

@Service
public class FunnelStageService {

	private final FunnelStageRepository stages;
	private final CompanyRepository companies;
	private final ContactRepository contacts;

	public FunnelStageService(
			FunnelStageRepository stages,
			CompanyRepository companies,
			ContactRepository contacts) {
		this.stages = stages;
		this.companies = companies;
		this.contacts = contacts;
	}

	@Transactional(readOnly = true)
	public List<FunnelStageResponse> list(Long companyId) {
		return stages.findByCompanyIdOrderByPositionAsc(companyId)
				.stream()
				.map(FunnelStageResponse::from)
				.toList();
	}

	@Transactional
	public FunnelStageResponse create(Long companyId, FunnelStageCreateRequest request) {
		String name = request.name().trim();
		ensureUniqueName(companyId, name, null);
		ensureUniquePosition(companyId, request.position(), null);

		Company company = companies.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Company not found"));

		FunnelStage stage = new FunnelStage();
		stage.setCompany(company);
		stage.setName(name);
		stage.setPosition(request.position());
		stage.setWon(Boolean.TRUE.equals(request.isWon()));
		stage.setLost(Boolean.TRUE.equals(request.isLost()));
		stage.setActive(true);

		return FunnelStageResponse.from(stages.save(stage));
	}

	@Transactional
	public FunnelStageResponse update(
			Long companyId,
			Long stageId,
			FunnelStageUpdateRequest request,
			Long moveContactsToStageId) {
		FunnelStage stage = find(companyId, stageId);

		String name = request.name() == null ? stage.getName() : request.name().trim();
		int position = request.position() == null ? stage.getPosition() : request.position();
		boolean won = request.isWon() == null ? stage.isWon() : request.isWon();
		boolean lost = request.isLost() == null ? stage.isLost() : request.isLost();
		boolean active = request.isActive() == null ? stage.isActive() : request.isActive();

		if (won && lost) {
			throw new ConflictException("isWon and isLost cannot both be true");
		}
		ensureUniqueName(companyId, name, stageId);
		ensureUniquePosition(companyId, position, stageId);

		if (!active) {
			reassignContactsIfNeeded(companyId, stage, moveContactsToStageId);
		}

		stage.setName(name);
		stage.setPosition(position);
		stage.setWon(won);
		stage.setLost(lost);
		stage.setActive(active);
		stages.save(stage);

		return FunnelStageResponse.from(stage);
	}

	@Transactional
	public void delete(Long companyId, Long stageId, Long moveContactsToStageId) {
		FunnelStage stage = find(companyId, stageId);
		reassignContactsIfNeeded(companyId, stage, moveContactsToStageId);
		stages.delete(stage);
	}

	private FunnelStage find(Long companyId, Long stageId) {
		return stages.findByIdAndCompanyId(stageId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Funnel stage not found"));
	}

	private void reassignContactsIfNeeded(
			Long companyId,
			FunnelStage stage,
			Long moveContactsToStageId) {
		List<Contact> linked = contacts.findByStageId(stage.getId());
		if (linked.isEmpty()) {
			return;
		}
		if (moveContactsToStageId == null) {
			throw new ConflictException("Funnel stage has contacts and no destination stage was provided");
		}
		if (moveContactsToStageId.equals(stage.getId())) {
			throw new ConflictException("Destination stage must be different from the current stage");
		}
		FunnelStage destination = find(companyId, moveContactsToStageId);
		if (!destination.isActive()) {
			throw new ConflictException("Destination funnel stage is inactive");
		}
		linked.forEach(contact -> contact.setStage(destination));
		contacts.saveAll(linked);
		contacts.flush();
	}

	private void ensureUniqueName(Long companyId, String name, Long excludeId) {
		boolean exists = excludeId == null
				? stages.existsByCompanyIdAndNameIgnoreCase(companyId, name)
				: stages.existsByCompanyIdAndNameIgnoreCaseAndIdNot(companyId, name, excludeId);
		if (exists) {
			throw new ConflictException("Funnel stage name already exists in this company");
		}
	}

	private void ensureUniquePosition(Long companyId, int position, Long excludeId) {
		boolean exists = excludeId == null
				? stages.existsByCompanyIdAndPosition(companyId, position)
				: stages.existsByCompanyIdAndPositionAndIdNot(companyId, position, excludeId);
		if (exists) {
			throw new ConflictException("Funnel stage position already exists in this company");
		}
	}
}
