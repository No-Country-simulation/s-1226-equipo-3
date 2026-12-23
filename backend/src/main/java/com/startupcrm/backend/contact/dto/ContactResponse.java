package com.startupcrm.backend.contact.dto;

import java.util.List;

import com.startupcrm.backend.contact.ContactType;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ContactResponse", description = "Representación de lectura de un contacto.")
public record ContactResponse(
        @Schema(example = "42")
        Long id,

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
        Long funnelStageId,

        @Schema(description = "Nombre de la etapa comercial.", example = "En seguimiento")
        String commercialStatus,

        @Schema(example = "2")
        Long assignedToUserId,

        List<String> tags) {
}