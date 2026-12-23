package com.startupcrm.backend.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

	@Query("select u from User u join fetch u.company where lower(u.email) = lower(:email)")
	Optional<User> findWithCompanyByEmail(@Param("email") String email);

	boolean existsByEmailIgnoreCase(String email);
}
