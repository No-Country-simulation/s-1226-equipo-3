package com.startupcrm.backend.contact;

import com.startupcrm.backend.tag.Tag;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "contact_tags")
@IdClass(ContactTagId.class)
public class ContactTag {

	@Id
	@Column(name = "contact_id", nullable = false)
	private Long contactId;

	@Id
	@Column(name = "tag_id", nullable = false)
	private Long tagId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "contact_id", nullable = false, insertable = false, updatable = false)
	private Contact contact;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tag_id", nullable = false, insertable = false, updatable = false)
	private Tag tag;

	public ContactTag() {
	}

	public ContactTag(Contact contact, Tag tag) {
		this.contactId = contact.getId();
		this.tagId = tag.getId();
		this.contact = contact;
		this.tag = tag;
	}

	public Long getContactId() {
		return contactId;
	}

	public Long getTagId() {
		return tagId;
	}

	public Contact getContact() {
		return contact;
	}

	public Tag getTag() {
		return tag;
	}
}
