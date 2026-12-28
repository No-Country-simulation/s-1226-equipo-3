package com.startupcrm.backend.user;

import com.startupcrm.backend.common.PageResponse;
import com.startupcrm.backend.common.exception.ConflictException;
import com.startupcrm.backend.common.exception.ResourceNotFoundException;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.company.CompanyRepository;
import com.startupcrm.backend.user.dto.CreateUserRequest;
import com.startupcrm.backend.user.dto.UpdateUserRequest;
import com.startupcrm.backend.user.dto.UserDirectoryResponse;
import com.startupcrm.backend.user.dto.UserResponse;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final CompanyRepository companies;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, CompanyRepository companies, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.companies = companies;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(Long companyId, String search, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("fullName").ascending());

        Page<User> result = search == null || search.isBlank()
                ? users.findByCompanyId(companyId, pageable)
                : users.searchByCompanyId(companyId, search.trim(), pageable);

        return PageResponse.from(result.map(UserResponse::from));
    }

    @Transactional(readOnly = true)
    public List<UserDirectoryResponse> directory(Long companyId) {
        return users.findByCompanyId(companyId, Pageable.unpaged()).getContent().stream()
                .map(UserDirectoryResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse create(Long companyId, CreateUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already registered");
        }

        Company company = companies.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        User user = new User();
        user.setCompany(company);
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());

        return UserResponse.from(users.save(user));
    }

    @Transactional
    public UserResponse update(Long companyId, Long userId, UpdateUserRequest request) {
        User user = find(companyId, userId);

        UserRole newRole = request.role() == null ? user.getRole() : request.role();
        boolean newActive = request.active() == null ? user.isActive() : request.active();
        ensureNotLastAdmin(companyId, user, newRole, newActive);

        if (request.fullName() != null) {
            user.setFullName(request.fullName().trim());
        }
        user.setRole(newRole);
        user.setActive(newActive);

        return UserResponse.from(users.save(user));
    }

    @Transactional
    public void deactivate(Long companyId, Long userId) {
        User user = find(companyId, userId);
        ensureNotLastAdmin(companyId, user, user.getRole(), false);
        user.setActive(false);
        users.save(user);
    }

    private User find(Long companyId, Long userId) {
        return users.findByIdAndCompanyId(userId, companyId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void ensureNotLastAdmin(Long companyId, User user, UserRole newRole, boolean newActive) {
        boolean wasAdmin = user.getRole() == UserRole.ADMIN && user.isActive();
        boolean remainsAdmin = newRole == UserRole.ADMIN && newActive;

        if (wasAdmin && !remainsAdmin
                && users.countByCompanyIdAndRoleAndActiveTrue(companyId, UserRole.ADMIN) <= 1) {
            throw new ConflictException("Cannot remove the last active admin");
        }
    }
}
