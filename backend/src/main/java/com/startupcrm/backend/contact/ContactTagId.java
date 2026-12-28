package com.startupcrm.backend.contact;

import java.io.Serializable;
import java.util.Objects;

public class ContactTagId implements Serializable {

	private Long contactId;
	private Long tagId;

	public ContactTagId() {
	}

	public ContactTagId(Long contactId, Long tagId) {
		this.contactId = contactId;
		this.tagId = tagId;
	}

	public Long getContactId() {
		return contactId;
	}

	public Long getTagId() {
		return tagId;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof ContactTagId that)) {
			return false;
		}
		return Objects.equals(contactId, that.contactId) && Objects.equals(tagId, that.tagId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(contactId, tagId);
	}
}
