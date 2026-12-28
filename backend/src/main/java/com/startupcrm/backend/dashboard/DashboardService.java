package com.startupcrm.backend.dashboard;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.contact.ContactType;
import com.startupcrm.backend.conversation.Channel;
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

	@Transactional(readOnly = true)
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

		long whatsappSent = messages.countByCompanyIdAndDirectionAndChannel(companyId, Direction.OUTBOUND, Channel.WHATSAPP);
		long whatsappReceived = messages.countByCompanyIdAndDirectionAndChannel(companyId, Direction.INBOUND, Channel.WHATSAPP);
		long emailSent = messages.countByCompanyIdAndDirectionAndChannel(companyId, Direction.OUTBOUND, Channel.EMAIL);
		long emailReceived = messages.countByCompanyIdAndDirectionAndChannel(companyId, Direction.INBOUND, Channel.EMAIL);

		double firstResponseMinutes = computeFirstResponseMinutes(companyId);
		int slaTargetMinutes = 20;
		double conversionRate = computeConversionRate(active);
		double onTimeTasksRate = computeOnTimeTasksRate(companyId);

		return new DashboardSummary(
				active.size(), leads, customers, outbound, responseRate, overdue,
				whatsappSent, whatsappReceived, emailSent, emailReceived,
				firstResponseMinutes, slaTargetMinutes, conversionRate, onTimeTasksRate);
	}

	private double computeFirstResponseMinutes(Long companyId) {
		// Para cada conversación, tiempo del primer INBOUND al primer OUTBOUND posterior.
		List<Object[]> rows = messages.findFirstResponseTimesByCompany(companyId);
		if (rows.isEmpty()) {
			return 0.0;
		}
		double totalMinutes = rows.stream()
				.mapToDouble(row -> ((Number) row[1]).doubleValue() / 60000.0)
				.sum();
		return totalMinutes / rows.size();
	}

	private double computeConversionRate(List<Contact> active) {
		long totalLeads = active.stream().filter(c -> c.getType() == ContactType.LEAD || c.getType() == ContactType.CUSTOMER).count();
		if (totalLeads == 0) {
			return 0.0;
		}
		long converted = active.stream().filter(c -> c.getType() == ContactType.CUSTOMER).count();
		return (double) converted / totalLeads;
	}

	private double computeOnTimeTasksRate(Long companyId) {
		List<com.startupcrm.backend.task.Task> all = tasks.findByCompanyIdAndDeletedAtIsNull(companyId,
				org.springframework.data.domain.Pageable.unpaged()).getContent();
		long completed = all.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
		if (completed == 0) {
			return 0.0;
		}
		long onTime = all.stream()
				.filter(t -> t.getStatus() == TaskStatus.COMPLETED)
				.filter(t -> t.getDueAt() != null && t.getCompletedAt() != null && !t.getCompletedAt().isAfter(t.getDueAt()))
				.count();
		return (double) onTime / completed;
	}

	@Transactional(readOnly = true)
	public List<FunnelCount> funnel(Long companyId) {
		List<Contact> active = contacts.findByCompanyIdAndDeletedAtIsNull(companyId);
		return stages.findByCompanyIdOrderByPositionAsc(companyId).stream()
				.map(stage -> new FunnelCount(stage.getId(), stage.getName(),
						active.stream().filter(contact -> contact.getStage().getId().equals(stage.getId())).count()))
				.toList();
	}
}
