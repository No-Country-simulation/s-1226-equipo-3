package com.startupcrm.backend.conversation;

import java.time.OffsetDateTime;

import com.startupcrm.backend.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "messages")
public class Message {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "created_at", nullable = false, updatable = false)
	private OffsetDateTime createdAt;

	@jakarta.persistence.PrePersist
	void onCreate() {
		if (createdAt == null) createdAt = OffsetDateTime.now();
	}

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "conversation_id", nullable = false)
	private Conversation conversation;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "sender_user_id")
	private User sender;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Direction direction;

	@Column(nullable = false, columnDefinition = "text")
	private String body;

	@Column(name = "provider_message_id", length = 255)
	private String providerMessageId;

	@Enumerated(EnumType.STRING)
	@Column(name = "delivery_status", nullable = false, length = 20)
	private DeliveryStatus deliveryStatus = DeliveryStatus.QUEUED;

	@Column(name = "sent_at")
	private OffsetDateTime sentAt;

	@Column(name = "received_at")
	private OffsetDateTime receivedAt;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(columnDefinition = "jsonb", nullable = false)
	private String metadata = "{}";

	public Long getId() { return id; }
	public OffsetDateTime getCreatedAt() { return createdAt; }
	public Conversation getConversation() { return conversation; }
	public void setConversation(Conversation conversation) { this.conversation = conversation; }
	public User getSender() { return sender; }
	public void setSender(User sender) { this.sender = sender; }
	public Direction getDirection() { return direction; }
	public void setDirection(Direction direction) { this.direction = direction; }
	public String getBody() { return body; }
	public void setBody(String body) { this.body = body; }
	public String getProviderMessageId() { return providerMessageId; }
	public void setProviderMessageId(String providerMessageId) { this.providerMessageId = providerMessageId; }
	public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
	public void setDeliveryStatus(DeliveryStatus deliveryStatus) { this.deliveryStatus = deliveryStatus; }
	public OffsetDateTime getSentAt() { return sentAt; }
	public void setSentAt(OffsetDateTime sentAt) { this.sentAt = sentAt; }
	public OffsetDateTime getReceivedAt() { return receivedAt; }
	public void setReceivedAt(OffsetDateTime receivedAt) { this.receivedAt = receivedAt; }
	public String getMetadata() { return metadata; }
	public void setMetadata(String metadata) { this.metadata = metadata; }
}
