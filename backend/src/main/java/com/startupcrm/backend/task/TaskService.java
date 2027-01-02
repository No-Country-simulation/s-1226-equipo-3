package com.startupcrm.backend.task;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.task.dto.TaskCreateRequest;
import com.startupcrm.backend.task.dto.TaskResponse;
import com.startupcrm.backend.task.dto.TaskSummaryResponse;
import com.startupcrm.backend.task.dto.TaskUpdateRequest;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

@Service
public class TaskService {
	private final TaskRepository tasks;
	private final CompanyRepository companies;
	private final ContactRepository contacts;
	private final UserRepository users;

	public TaskService(TaskRepository tasks, CompanyRepository companies, ContactRepository contacts, UserRepository users) {
		this.tasks = tasks;
		this.companies = companies;
		this.contacts = contacts;
		this.users = users;
	}

	@Transactional(readOnly = true)
	public PageResponse<TaskResponse> list(Long companyId, Integer page, Integer size, String status, Long assignedTo,
			Long contactId, String origin, Boolean overdue, String dueFrom, String dueTo, String q) {
		int safePage = page != null && page >= 0 ? page : 0;
		int safeSize = size != null && size > 0 ? Math.min(size, 100) : 20;
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

		List<Task> all = tasks.findByCompanyIdAndDeletedAtIsNull(companyId, Pageable.unpaged()).getContent();
		List<Task> filtered = all.stream()
				.filter(t -> status == null || status.isBlank() || t.getStatus().name().equalsIgnoreCase(status))
				.filter(t -> assignedTo == null || (t.getAssignedTo() != null && t.getAssignedTo().getId().equals(assignedTo)))
				.filter(t -> contactId == null || (t.getContact() != null && t.getContact().getId().equals(contactId)))
				.filter(t -> origin == null || origin.isBlank() || (t.getOrigin() != null && t.getOrigin().name().equalsIgnoreCase(origin)))
				.filter(t -> !Boolean.TRUE.equals(overdue) || (t.getStatus() == TaskStatus.PENDING && t.getDueAt() != null && t.getDueAt().isBefore(now)))
				.filter(t -> dueFrom == null || dueFrom.isBlank() || (t.getDueAt() != null && !t.getDueAt().isBefore(OffsetDateTime.parse(dueFrom))))
				.filter(t -> dueTo == null || dueTo.isBlank() || (t.getDueAt() != null && !t.getDueAt().isAfter(OffsetDateTime.parse(dueTo))))
				.filter(t -> q == null || q.isBlank() || matchesQuery(t, q))
				.sorted(Comparator.comparing(Task::getDueAt, Comparator.nullsLast(Comparator.reverseOrder()))
						.thenComparing(Task::getId, Comparator.reverseOrder()))
				.collect(Collectors.toList());

		int from = Math.min(safePage * safeSize, filtered.size());
		int to = Math.min(from + safeSize, filtered.size());
		List<TaskResponse> content = filtered.subList(from, to).stream().map(TaskResponse::from).toList();
		Page<Task> pageResult = new PageImpl<>(filtered.subList(from, to), PageRequest.of(safePage, safeSize), filtered.size());
		return new PageResponse<>(content, safePage, safeSize, pageResult.getTotalElements(), pageResult.getTotalPages());
	}

	private boolean matchesQuery(Task t, String q) {
		String needle = q.toLowerCase(Locale.ROOT).trim();
		if (t.getTitle() != null && t.getTitle().toLowerCase(Locale.ROOT).contains(needle)) return true;
		if (t.getDescription() != null && t.getDescription().toLowerCase(Locale.ROOT).contains(needle)) return true;
		if (t.getContact() != null) {
			String name = (t.getContact().getFirstName() + " " + (t.getContact().getLastName() == null ? "" : t.getContact().getLastName())).toLowerCase(Locale.ROOT);
			if (name.contains(needle)) return true;
			if (t.getContact().getCompanyName() != null && t.getContact().getCompanyName().toLowerCase(Locale.ROOT).contains(needle)) return true;
		}
		return false;
	}

	@Transactional(readOnly = true)
	public TaskSummaryResponse summary(Long companyId) {
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
		OffsetDateTime startOfToday = now.toLocalDate().atStartOfDay().atOffset(ZoneOffset.UTC);
		OffsetDateTime endOfToday = startOfToday.plusDays(1).minusNanos(1);

		List<Task> all = tasks.findByCompanyIdAndDeletedAtIsNull(companyId, Pageable.unpaged()).getContent();
		long overdue = all.stream()
				.filter(t -> t.getStatus() == TaskStatus.PENDING)
				.filter(t -> t.getDueAt() != null && t.getDueAt().isBefore(now))
				.count();
		long today = all.stream()
				.filter(t -> t.getStatus() == TaskStatus.PENDING)
				.filter(t -> t.getDueAt() != null && !t.getDueAt().isBefore(startOfToday) && !t.getDueAt().isAfter(endOfToday))
				.count();
		long upcoming = all.stream()
				.filter(t -> t.getStatus() == TaskStatus.PENDING)
				.filter(t -> t.getDueAt() != null && t.getDueAt().isAfter(endOfToday))
				.count();
		long completed = all.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
		return new TaskSummaryResponse(overdue, today, upcoming, completed);
	}

	@Transactional
	public TaskResponse create(Long companyId, Long creatorUserId, TaskCreateRequest request) {
		Task task = new Task();
		task.setCompany(companies.findById(companyId).orElseThrow(() -> new ResourceNotFoundException("Company not found")));
		if (request.contactId() != null) {
			Contact contact = contacts.findByIdAndCompanyIdAndDeletedAtIsNull(request.contactId(), companyId)
					.orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
			task.setContact(contact);
		}
		User assigned = users.findByIdAndCompanyId(request.assignedToUserId(), companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
		User creator = users.findByIdAndCompanyId(creatorUserId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Creator user not found"));
		task.setAssignedTo(assigned);
		task.setCreatedBy(creator);
		task.setTitle(request.title().trim());
		task.setDescription(request.description());
		task.setDueAt(request.dueAt());
		task.setReminderAt(request.reminderAt());
		task.setSuggestedChannel(request.suggestedChannel());
		task.setOrigin(request.origin() == null ? TaskOrigin.MANUAL : request.origin());
		task.setRuleKey(request.ruleKey());
		task.setStatus(TaskStatus.PENDING);
		return TaskResponse.from(tasks.save(task));
	}

	@Transactional(readOnly = true)
	public List<TaskResponse> dueReminders(Long companyId) {
		return tasks.findByCompanyIdAndDeletedAtIsNullAndReminderAtLessThanEqualAndStatus(
				companyId, OffsetDateTime.now(), TaskStatus.PENDING)
				.stream().map(TaskResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public TaskResponse get(Long companyId, Long taskId) {
		return TaskResponse.from(find(companyId, taskId));
	}

	@Transactional
	public TaskResponse update(Long companyId, Long taskId, TaskUpdateRequest request) {
		Task task = find(companyId, taskId);
		if (request.title() != null) task.setTitle(request.title().trim());
		if (request.description() != null) task.setDescription(request.description());
		if (request.dueAt() != null) task.setDueAt(request.dueAt());
		if (request.reminderAt() != null) task.setReminderAt(request.reminderAt());
		if (request.status() != null) {
			task.setStatus(request.status());
			if (request.status() == TaskStatus.PENDING) {
				task.setCompletedAt(null);
			} else if (request.status() == TaskStatus.COMPLETED) {
				task.setCompletedAt(task.getCompletedAt() == null ? OffsetDateTime.now() : task.getCompletedAt());
			} else if (request.status() == TaskStatus.CANCELLED) {
				task.setCompletedAt(null);
			}
		}
		if (request.suggestedChannel() != null) task.setSuggestedChannel(request.suggestedChannel());
		if (request.origin() != null) task.setOrigin(request.origin());
		if (request.ruleKey() != null) task.setRuleKey(request.ruleKey());
		if (request.assignedToUserId() != null) {
			User assigned = users.findByIdAndCompanyId(request.assignedToUserId(), companyId)
					.orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
			task.setAssignedTo(assigned);
		}
		if (request.contactId() != null) {
			Contact contact = contacts.findByIdAndCompanyIdAndDeletedAtIsNull(request.contactId(), companyId)
					.orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
			task.setContact(contact);
		}
		return TaskResponse.from(tasks.save(task));
	}

	@Transactional
	public TaskResponse complete(Long companyId, Long taskId) {
		Task task = find(companyId, taskId);
		if (task.getStatus() != TaskStatus.COMPLETED) {
			task.setStatus(TaskStatus.COMPLETED);
			task.setCompletedAt(OffsetDateTime.now());
			tasks.save(task);
		}
		return TaskResponse.from(task);
	}

	@Transactional
	public void delete(Long companyId, Long taskId) {
		Task task = find(companyId, taskId);
		task.setDeletedAt(OffsetDateTime.now());
		tasks.save(task);
	}

	private Task find(Long companyId, Long taskId) {
		return tasks.findByIdAndCompanyIdAndDeletedAtIsNull(taskId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found"));
	}
}
