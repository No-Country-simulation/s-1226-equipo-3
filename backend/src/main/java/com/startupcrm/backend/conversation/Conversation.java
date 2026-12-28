package com.startupcrm.backend.conversation;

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
@Table(name = "conversations")
public class Conversation extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "contact_id", nullable = false)
	private Contact contact;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Channel channel;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ConversationStatus status = ConversationStatus.OPEN;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "assigned_to_user_id")
	private User assignedTo;

	@Column(name = "external_thread_id", length = 255)
	private String externalThreadId;

	@Column(name = "last_message_at")
	private OffsetDateTime lastMessageAt;

	public Company getCompany() { return company; }
	public void setCompany(Company company) { this.company = company; }
	public Contact getContact() { return contact; }
	public void setContact(Contact contact) { this.contact = contact; }
	public Channel getChannel() { return channel; }
	public void setChannel(Channel channel) { this.channel = channel; }
	public ConversationStatus getStatus() { return status; }
	public void setStatus(ConversationStatus status) { this.status = status; }
	public User getAssignedTo() { return assignedTo; }
	public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; }
	public String getExternalThreadId() { return externalThreadId; }
	public void setExternalThreadId(String externalThreadId) { this.externalThreadId = externalThreadId; }
	public OffsetDateTime getLastMessageAt() { return lastMessageAt; }
	public void setLastMessageAt(OffsetDateTime lastMessageAt) { this.lastMessageAt = lastMessageAt; }
}
