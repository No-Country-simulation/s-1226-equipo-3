package com.startupcrm.backend.tag.dto;

import java.time.OffsetDateTime;

import com.startupcrm.backend.tag.Tag;

public record TagResponse(
		Long id,
		String name,
		String color,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt) {

	public static TagResponse from(Tag tag) {
		return new TagResponse(
				tag.getId(),
				tag.getName(),
				tag.getColor(),
				tag.getCreatedAt(),
				tag.getUpdatedAt());
	}
}
