package com.startupcrm.backend.conversation;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
	@EntityGraph(attributePaths = {"contact", "assignedTo"})
	Optional<Conversation> findByIdAndCompanyId(Long id, Long companyId);
	Optional<Conversation> findByCompanyIdAndContactIdAndChannelAndStatus(Long companyId, Long contactId, Channel channel, ConversationStatus status);
	@EntityGraph(attributePaths = {"contact", "assignedTo"})
	Page<Conversation> findByCompanyId(Long companyId, Pageable pageable);
}
