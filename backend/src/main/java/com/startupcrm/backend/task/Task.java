package com.startupcrm.backend.task;

import java.time.OffsetDateTime;

import com.startupcrm.backend.common.BaseEntity;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tasks")
public class Task extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "contact_id")
	private Contact contact;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "assigned_to_user_id", nullable = false)
	private User assignedTo;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by_user_id", nullable = false)
	private User createdBy;
	@Column(nullable = false, length = 200)
	private String title;
	@Column(columnDefinition = "text")
	private String description;
	@Column(name = "due_at")
	private OffsetDateTime dueAt;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TaskStatus status = TaskStatus.PENDING;
	@Column(name = "reminder_at")
	private OffsetDateTime reminderAt;
	@Column(name = "completed_at")
	private OffsetDateTime completedAt;
	@Column(name = "deleted_at")
	private OffsetDateTime deletedAt;
	@Column(name = "suggested_channel", length = 20)
	private String suggestedChannel;
	@Column(name = "origin", nullable = false, length = 20)
	@Enumerated(EnumType.STRING)
	private TaskOrigin origin = TaskOrigin.MANUAL;
	@Column(name = "rule_key", length = 60)
	private String ruleKey;

	public Company getCompany() { return company; } public void setCompany(Company company) { this.company = company; }
	public Contact getContact() { return contact; } public void setContact(Contact contact) { this.contact = contact; }
	public User getAssignedTo() { return assignedTo; } public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; }
	public User getCreatedBy() { return createdBy; } public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
	public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
	public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
	public OffsetDateTime getDueAt() { return dueAt; } public void setDueAt(OffsetDateTime dueAt) { this.dueAt = dueAt; }
	public TaskStatus getStatus() { return status; } public void setStatus(TaskStatus status) { this.status = status; }
	public OffsetDateTime getReminderAt() { return reminderAt; } public void setReminderAt(OffsetDateTime reminderAt) { this.reminderAt = reminderAt; }
	public OffsetDateTime getCompletedAt() { return completedAt; } public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
	public OffsetDateTime getDeletedAt() { return deletedAt; } public void setDeletedAt(OffsetDateTime deletedAt) { this.deletedAt = deletedAt; }
	public String getSuggestedChannel() { return suggestedChannel; } public void setSuggestedChannel(String suggestedChannel) { this.suggestedChannel = suggestedChannel; }
	public TaskOrigin getOrigin() { return origin; } public void setOrigin(TaskOrigin origin) { this.origin = origin; }
	public String getRuleKey() { return ruleKey; } public void setRuleKey(String ruleKey) { this.ruleKey = ruleKey; }
}
