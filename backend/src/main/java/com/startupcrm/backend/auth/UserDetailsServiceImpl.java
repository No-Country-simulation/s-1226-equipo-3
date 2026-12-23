package com.startupcrm.backend.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.startupcrm.backend.user.User;
import com.startupcrm.backend.user.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final UserRepository users;

	public UserDetailsServiceImpl(UserRepository users) {
		this.users = users;
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User user = users.findWithCompanyByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return new UserPrincipal(
				user.getId(),
				user.getCompany().getId(),
				user.getEmail(),
				user.getFullName(),
				user.getPasswordHash(),
				user.getRole(),
				user.isActive());
	}
}
