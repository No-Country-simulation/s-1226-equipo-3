package com.startupcrm.backend.conversation;

import java.time.OffsetDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.startupcrm.backend.channel.ChannelProvider;
import com.startupcrm.backend.channel.ChannelType;
import com.startupcrm.backend.channel.OutboundMessage;
import com.startupcrm.backend.channel.ProviderResponse;
import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.common.exception.ConflictException;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactRepository;
import com.startupcrm.backend.conversation.dto.ConversationCreateRequest;
import com.startupcrm.backend.conversation.dto.ConversationResponse;
import com.startupcrm.backend.conversation.dto.ConversationUpdateRequest;
import com.startupcrm.backend.conversation.dto.MessageResponse;
import com.startupcrm.backend.conversation.dto.MessageSendRequest;
import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

@Service
public class ConversationService {
	private final ConversationRepository conversations;
	private final MessageRepository messages;
	private final ContactRepository contacts;
	private final CompanyRepository companies;
	private final UserRepository users;
	private final Map<ChannelType, ChannelProvider> providers;

	public ConversationService(ConversationRepository conversations, MessageRepository messages,
			ContactRepository contacts, CompanyRepository companies, UserRepository users,
			List<ChannelProvider> providerList) {
		this.conversations = conversations;
		this.messages = messages;
		this.contacts = contacts;
		this.companies = companies;
		this.users = users;
		EnumMap<ChannelType, ChannelProvider> map = new EnumMap<>(ChannelType.class);
		providerList.forEach(provider -> map.put(provider.channel(), provider));
		this.providers = map;
	}

	@Transactional(readOnly = true)
	public PageResponse<ConversationResponse> list(Long companyId, Channel channel, ConversationStatus status,
			Long assignedTo, String q, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("lastMessageAt"), Sort.Order.desc("id")));
		Page<Conversation> result = conversations.findByCompanyId(companyId, pageable);
		Page<Conversation> filtered = result;
		if (channel != null || status != null || assignedTo != null || (q != null && !q.isBlank())) {
			String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
			List<Conversation> rows = result.getContent().stream()
					.filter(item -> channel == null || item.getChannel() == channel)
					.filter(item -> status == null || item.getStatus() == status)
					.filter(item -> assignedTo == null || (item.getAssignedTo() != null && item.getAssignedTo().getId().equals(assignedTo)))
					.filter(item -> query.isEmpty() || ((item.getContact().getFirstName() + " " + (item.getContact().getLastName() == null ? "" : item.getContact().getLastName())).trim().toLowerCase(Locale.ROOT).contains(query)))
					.toList();
			return new PageResponse<>(rows.stream().map(ConversationResponse::from).toList(), page, size, rows.size(), (rows.size() + size - 1) / size);
		}
		return new PageResponse<>(filtered.getContent().stream().map(ConversationResponse::from).toList(), page, size,
				filtered.getTotalElements(), filtered.getTotalPages());
	}

	@Transactional(readOnly = true)
	public ConversationResponse get(Long companyId, Long conversationId) {
		return ConversationResponse.from(find(companyId, conversationId));
	}

	@Transactional
	public ConversationResponse create(Long companyId, ConversationCreateRequest request) {
		Contact contact = contacts.findByIdAndCompanyIdAndDeletedAtIsNull(request.contactId(), companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Contact not found"));
		Channel channel = request.channel();
		conversations.findByCompanyIdAndContactIdAndChannelAndStatus(companyId, contact.getId(), channel, ConversationStatus.OPEN)
				.ifPresent(item -> { throw new ConflictException("Open conversation already exists for this contact and channel"); });
		Conversation conversation = new Conversation();
		conversation.setCompany(companies.findById(companyId).orElseThrow(() -> new ResourceNotFoundException("Company not found")));
		conversation.setContact(contact);
		conversation.setChannel(channel);
		conversation.setStatus(ConversationStatus.OPEN);
		return ConversationResponse.from(conversations.save(conversation));
	}

	@Transactional
	public ConversationResponse update(Long companyId, Long conversationId, ConversationUpdateRequest request) {
		Conversation conversation = find(companyId, conversationId);
		if (request.status() != null) conversation.setStatus(request.status());
		if (request.assignedToUserId() != null) {
			User assigned = users.findByIdAndCompanyId(request.assignedToUserId(), companyId)
					.orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
			conversation.setAssignedTo(assigned);
		}
		return ConversationResponse.from(conversations.save(conversation));
	}

	@Transactional(readOnly = true)
	public PageResponse<MessageResponse> messages(Long companyId, Long conversationId, int page, int size) {
		Conversation conversation = find(companyId, conversationId);
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
		Page<Message> result = messages.findByConversationId(conversation.getId(), pageable);
		return new PageResponse<>(result.getContent().stream().map(MessageResponse::from).toList(), page, size,
				result.getTotalElements(), result.getTotalPages());
	}

	@Transactional
	public MessageResponse send(Long companyId, Long conversationId, Long senderUserId, MessageSendRequest request) {
		Conversation conversation = find(companyId, conversationId);
		if (conversation.getStatus() == ConversationStatus.CLOSED) throw new ConflictException("Conversation is closed");

		Message queued = new Message();
		queued.setConversation(conversation);
		queued.setSender(users.findByIdAndCompanyId(senderUserId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Sender user not found")));
		queued.setDirection(Direction.OUTBOUND);
		queued.setBody(request.body().trim());
		queued.setDeliveryStatus(DeliveryStatus.QUEUED);
		queued = messages.save(queued);

		String recipient = conversation.getChannel() == Channel.EMAIL
				? conversation.getContact().getEmail()
				: conversation.getContact().getPhone();
		if (recipient == null || recipient.isBlank()) {
			queued.setDeliveryStatus(DeliveryStatus.FAILED);
			messages.save(queued);
			throw new ConflictException("Contact has no valid recipient for this channel");
		}

		ChannelType channelType = conversation.getChannel() == Channel.EMAIL ? ChannelType.EMAIL : ChannelType.WHATSAPP;
		ProviderResponse response = providers.get(channelType).send(new OutboundMessage(recipient, queued.getBody()));
		OffsetDateTime now = OffsetDateTime.now();
		queued.setProviderMessageId(response.providerMessageId());
		queued.setDeliveryStatus(DeliveryStatus.SENT);
		queued.setSentAt(now);
		messages.save(queued);
		conversation.setLastMessageAt(now);
		conversations.save(conversation);
		return MessageResponse.from(queued);
	}

	private Conversation find(Long companyId, Long conversationId) {
		return conversations.findByIdAndCompanyId(conversationId, companyId)
				.orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
	}
}
