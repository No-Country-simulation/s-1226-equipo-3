package com.startupcrm.backend.contact;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactTagRepository extends JpaRepository<ContactTag, ContactTagId> {

	@EntityGraph(attributePaths = "tag")
	List<ContactTag> findByContactIdIn(List<Long> contactIds);

	void deleteByContactId(Long contactId);

	void deleteByContactIdAndTagId(Long contactId, Long tagId);

	void deleteByTagId(Long tagId);
}
