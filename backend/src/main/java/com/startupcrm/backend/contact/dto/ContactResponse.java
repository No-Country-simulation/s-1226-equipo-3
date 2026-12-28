package com.startupcrm.backend.contact.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.startupcrm.backend.contact.Contact;
import com.startupcrm.backend.contact.ContactType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;

public record ContactResponse(
        @Schema(example = "42")
        Long id,
        String firstName,
        String lastName,
        @Schema(example = "Maria Lopez")
        String fullName,
        @Schema(example = "maria@example.com")
        String email,
        @Schema(example = "+5491112345678")
        String phone,
        @Schema(example = "Acme")
        String company,
        String notes,
        ContactType type,
        @Schema(example = "1")
        Long stageId,
        @Schema(description = "Nombre de la etapa comercial.", example = "En seguimiento")
        String commercialStatus,
        @Schema(example = "2")
        Long assignedToUserId,
        List<TagSummary> tags,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static ContactResponse from(Contact contact, List<TagSummary> tags) {
        String firstName = contact.getFirstName();
        String lastName = contact.getLastName();
        String fullName = lastName == null || lastName.isBlank()
                ? firstName
                : firstName + " " + lastName;
        return new ContactResponse(
                contact.getId(),
                firstName,
                lastName,
                fullName,
                contact.getEmail(),
                contact.getPhone(),
                contact.getCompanyName(),
                contact.getNotes(),
                contact.getType(),
                contact.getStage().getId(),
                contact.getStage().getName(),
                contact.getAssignedTo() == null ? null : contact.getAssignedTo().getId(),
                tags == null ? List.of() : tags,
                contact.getCreatedAt(),
                contact.getUpdatedAt());
    }

    @JsonProperty("funnelStageId")
    @Schema(hidden = true)
    public Long funnelStageId() {
        return stageId;
    }
}
