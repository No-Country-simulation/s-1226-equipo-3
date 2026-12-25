package com.startupcrm.backend.contact.dto;

import com.startupcrm.backend.tag.Tag;

public record TagSummary(Long id, String name) {

	public static TagSummary from(Tag tag) {
		return new TagSummary(tag.getId(), tag.getName());
	}
}
