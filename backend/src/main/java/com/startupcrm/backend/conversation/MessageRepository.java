package com.startupcrm.backend.conversation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {
	Page<Message> findByConversationId(Long conversationId, Pageable pageable);

	@Query("select count(m) from Message m where m.conversation.company.id = :companyId and m.direction = :direction")
	long countByCompanyIdAndDirection(@Param("companyId") Long companyId, @Param("direction") Direction direction);
}
