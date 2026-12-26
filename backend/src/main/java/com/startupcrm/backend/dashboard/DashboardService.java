package com.startupcrm.backend.dashboard;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.contact.ContactType;
import com.startupcrm.backend.conversation.Direction;
import com.startupcrm.backend.conversation.MessageRepository;
import com.startupcrm.backend.funnel.FunnelStage;
import com.startupcrm.backend.funnel.FunnelStageRepository;
import com.startupcrm.backend.task.TaskRepository;
import com.startupcrm.backend.task.TaskStatus;

@Service
public class DashboardService {
	private final ContactRepository contacts;
	private final FunnelStageRepository stages;
	private final TaskRepository tasks;
	private final MessageRepository messages;

	public DashboardService(ContactRepository contacts, FunnelStageRepository stages, TaskRepository tasks, MessageRepository messages) {
		this.contacts = contacts;
		this.stages = stages;
		this.tasks = tasks;
		this.messages = messages;
	}

	public DashboardSummary summary(Long companyId) {
		List<Contact> active = contacts.findByCompanyIdAndDeletedAtIsNull(companyId);
		long leads = active.stream().filter(contact -> contact.getType() == ContactType.LEAD).count();
		long customers = active.stream().filter(contact -> contact.getType() == ContactType.CUSTOMER).count();
		long overdue = tasks.findByCompanyIdAndDeletedAtIsNull(companyId, org.springframework.data.domain.Pageable.unpaged())
				.getContent().stream()
				.filter(task -> task.getStatus() == TaskStatus.PENDING)
				.filter(task -> task.getDueAt() != null && task.getDueAt().isBefore(OffsetDateTime.now()))
				.count();
		long outbound = messages.countByCompanyIdAndDirection(companyId, Direction.OUTBOUND);
		long inbound = messages.countByCompanyIdAndDirection(companyId, Direction.INBOUND);
		double responseRate = inbound == 0 ? 0.0 : Math.min(1.0, (double) outbound / inbound);
		return new DashboardSummary(active.size(), leads, customers, outbound, responseRate, overdue);
	}

	public List<FunnelCount> funnel(Long companyId) {
		List<Contact> active = contacts.findByCompanyIdAndDeletedAtIsNull(companyId);
		return stages.findByCompanyIdOrderByPositionAsc(companyId).stream()
				.map(stage -> new FunnelCount(stage.getId(), stage.getName(),
						active.stream().filter(contact -> contact.getStage().getId().equals(stage.getId())).count()))
				.toList();
	}
}
