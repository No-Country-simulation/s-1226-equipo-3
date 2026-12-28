package com.startupcrm.backend.contact;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import com.startupcrm.backend.common.BaseEntity;
import com.startupcrm.backend.company.Company;
import com.startupcrm.backend.funnel.FunnelStage;
import com.startupcrm.backend.tag.Tag;
import com.startupcrm.backend.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "contacts")
public class Contact extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContactType type = ContactType.LEAD;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", length = 80)
    private String lastName;

    @Column(length = 150)
    private String email;

    @Column(name = "phone_e164", length = 30)
    private String phone;

    @Column(name = "company", length = 150)
    private String companyName;

    @Column(columnDefinition = "text")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "funnel_stage_id", nullable = false)
    private FunnelStage stage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_user_id")
    private User assignedTo;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "contact_tags",
            joinColumns = @JoinColumn(name = "contact_id", insertable = false, updatable = false),
            inverseJoinColumns = @JoinColumn(name = "tag_id", insertable = false, updatable = false))
    private Set<Tag> tags = new HashSet<>();

    @Column(length = 40)
    private String source;

    @Column(name = "last_interaction_at")
    private OffsetDateTime lastInteractionAt;

    @Column(name = "deleted_at")
    private OffsetDateTime deletedAt;

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public ContactType getType() {
        return type;
    }

    public void setType(ContactType type) {
        this.type = type;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public FunnelStage getFunnelStage() {
        return stage;
    }

    public void setFunnelStage(FunnelStage funnelStage) {
        this.stage = funnelStage;
    }

    public FunnelStage getStage() {
        return stage;
    }

    public void setStage(FunnelStage stage) {
        this.stage = stage;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(User assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags == null ? new HashSet<>() : new HashSet<>(tags);
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public OffsetDateTime getLastInteractionAt() {
        return lastInteractionAt;
    }

    public void setLastInteractionAt(OffsetDateTime lastInteractionAt) {
        this.lastInteractionAt = lastInteractionAt;
    }

    public OffsetDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(OffsetDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}
