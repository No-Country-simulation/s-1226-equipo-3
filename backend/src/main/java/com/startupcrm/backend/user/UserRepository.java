package com.startupcrm.backend.user;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

	@Query("select u from User u join fetch u.company where lower(u.email) = lower(:email)")
	Optional<User> findWithCompanyByEmail(@Param("email") String email);

	@Query("select u from User u join fetch u.company where u.id = :id")
	Optional<User> findWithCompanyById(@Param("id") Long id);

	boolean existsByEmailIgnoreCase(String email);

	Optional<User> findByIdAndCompanyId(Long id, Long companyId);

	Page<User> findByCompanyId(Long companyId, Pageable pageable);

	@Query("""
			select u from User u
			where u.company.id = :companyId
			  and (
			    lower(u.fullName) like lower(concat('%', :q, '%'))
			    or lower(u.email) like lower(concat('%', :q, '%'))
			  )
			""")
	Page<User> searchByCompanyId(
			@Param("companyId") Long companyId,
			@Param("q") String q,
			Pageable pageable);

	long countByCompanyIdAndRoleAndActiveTrue(Long companyId, UserRole role);
}
