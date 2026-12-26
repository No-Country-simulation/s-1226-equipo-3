package com.startupcrm.backend.savedview;

import com.startupcrm.backend.common.BaseEntity;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "saved_views")
public class SavedView extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;
	@Column(nullable = false, length = 150)
	private String name;
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SavedViewModule module;
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false, columnDefinition = "jsonb")
	private String filters = "{}";
	@Column(name = "is_shared", nullable = false)
	private boolean shared;

	public Company getCompany() { return company; } public void setCompany(Company company) { this.company = company; }
	public User getUser() { return user; } public void setUser(User user) { this.user = user; }
	public String getName() { return name; } public void setName(String name) { this.name = name; }
	public SavedViewModule getModule() { return module; } public void setModule(SavedViewModule module) { this.module = module; }
	public String getFilters() { return filters; } public void setFilters(String filters) { this.filters = filters; }
	public boolean isShared() { return shared; } public void setShared(boolean shared) { this.shared = shared; }
}
