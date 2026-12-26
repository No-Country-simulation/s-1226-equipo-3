package com.startupcrm.backend.conversation;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {
	Page<Message> findByConversationId(Long conversationId, Pageable pageable);

	@Query("select count(m) from Message m where m.conversation.company.id = :companyId and m.direction = :direction")
	long countByCompanyIdAndDirection(@Param("companyId") Long companyId, @Param("direction") Direction direction);

	@Query("""
			select count(m) from Message m
			join m.conversation c
			where c.company.id = :companyId
			  and m.direction = :direction
			  and c.channel = :channel
			""")
	long countByCompanyIdAndDirectionAndChannel(@Param("companyId") Long companyId,
			@Param("direction") Direction direction, @Param("channel") Channel channel);

	@Query("""
			select m from Message m
			join m.conversation c
			where c.company.id = :companyId
			  and m.createdAt >= coalesce(:from, m.createdAt)
			  and m.createdAt <= coalesce(:to, m.createdAt)
			  and (:agentId is null or c.assignedTo.id = :agentId)
			  and (:channel is null or c.channel = :channel)
			order by m.createdAt asc
			""")
	List<Message> findByCompanyIdAndFilters(@Param("companyId") Long companyId,
			@Param("from") OffsetDateTime from, @Param("to") OffsetDateTime to,
			@Param("agentId") Long agentId, @Param("channel") Channel channel);

	@Query(nativeQuery = true, value = """
			SELECT m.conversation_id,
			       (EXTRACT(EPOCH FROM (
			         MIN(CASE WHEN m.direction = 'OUTBOUND' AND m.sent_at IS NOT NULL THEN m.sent_at END) -
			         MIN(CASE WHEN m.direction = 'INBOUND' AND m.received_at IS NOT NULL THEN m.received_at END)
			       )) * 1000) AS diff_ms
			FROM messages m
			JOIN conversations c ON c.id = m.conversation_id
			WHERE c.company_id = :companyId
			GROUP BY m.conversation_id
			HAVING MIN(CASE WHEN m.direction = 'INBOUND' THEN 1 END) IS NOT NULL
			   AND MIN(CASE WHEN m.direction = 'OUTBOUND' AND m.sent_at IS NOT NULL THEN 1 END) IS NOT NULL
			   AND MIN(CASE WHEN m.direction = 'OUTBOUND' AND m.sent_at IS NOT NULL THEN m.sent_at END) >
			       MIN(CASE WHEN m.direction = 'INBOUND' AND m.received_at IS NOT NULL THEN m.received_at END)
			""")
	List<Object[]> findFirstResponseTimesByCompany(@Param("companyId") Long companyId);
}
