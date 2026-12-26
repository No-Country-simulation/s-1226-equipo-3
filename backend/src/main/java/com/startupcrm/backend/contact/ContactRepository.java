package com.startupcrm.backend.contact;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContactRepository extends JpaRepository<Contact, Long> {

	@Query("""
			select c from Contact c
			where c.company.id = :companyId
			  and c.deletedAt is null
			  and (:q = '' or lower(c.firstName) like lower(concat('%', :q, '%'))
			      or lower(c.lastName) like lower(concat('%', :q, '%'))
			      or lower(c.email) like lower(concat('%', :q, '%'))
			      or lower(c.phone) like lower(concat('%', :q, '%'))
			      or lower(c.companyName) like lower(concat('%', :q, '%')))
			  and (:type is null or c.type = :type)
			  and (:stageId is null or c.stage.id = :stageId)
			  and (:assignedTo is null or c.assignedTo.id = :assignedTo)
			  and (:tagId is null or exists (
			      select 1 from ContactTag ct where ct.contact = c and ct.tag.id = :tagId))
			""")
	@EntityGraph(attributePaths = "stage")
	Page<Contact> search(
			@Param("companyId") Long companyId,
			@Param("q") String q,
			@Param("type") ContactType type,
			@Param("stageId") Long stageId,
			@Param("assignedTo") Long assignedTo,
			@Param("tagId") Long tagId,
			Pageable pageable);

	@EntityGraph(attributePaths = "stage")
	Optional<Contact> findByIdAndCompanyIdAndDeletedAtIsNull(Long id, Long companyId);

	boolean existsByCompanyIdAndEmailIgnoreCaseAndDeletedAtIsNull(Long companyId, String email);

	boolean existsByCompanyIdAndEmailIgnoreCaseAndDeletedAtIsNullAndIdNot(
			Long companyId, String email, Long id);

	boolean existsByCompanyIdAndPhoneAndDeletedAtIsNull(Long companyId, String phone);

	boolean existsByCompanyIdAndPhoneAndDeletedAtIsNullAndIdNot(Long companyId, String phone, Long id);

	List<Contact> findByStageId(Long stageId);

	@EntityGraph(attributePaths = { "stage", "assignedTo" })
	List<Contact> findByCompanyIdAndDeletedAtIsNull(Long companyId);
}
