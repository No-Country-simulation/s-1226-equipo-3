package com.startupcrm.backend.task;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

	public PageResponse<TaskResponse> list(Long companyId, int page, int size) {
		Page<Task> result = tasks.findByCompanyIdAndDeletedAtIsNull(companyId,
				PageRequest.of(page, size, Sort.by(Sort.Order.desc("dueAt"), Sort.Order.desc("id"))));
		return new PageResponse<>(result.getContent().stream().map(TaskResponse::from).toList(), page, size,
				result.getTotalElements(), result.getTotalPages());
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
		task.setStatus(TaskStatus.PENDING);
		return TaskResponse.from(tasks.save(task));
	}

	public List<TaskResponse> dueReminders(Long companyId) {
		return tasks.findByCompanyIdAndDeletedAtIsNullAndReminderAtLessThanEqualAndStatus(
				companyId, OffsetDateTime.now(), TaskStatus.PENDING)
				.stream().map(TaskResponse::from).toList();
	}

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
		if (request.status() != null) task.setStatus(request.status());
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
