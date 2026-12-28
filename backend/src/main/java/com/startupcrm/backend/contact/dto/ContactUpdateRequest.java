package com.startupcrm.backend.contact.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.startupcrm.backend.contact.ContactType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(name = "ContactUpdateRequest", description = "Datos parciales para actualizar un contacto.")
public record ContactUpdateRequest(
        @Schema(description = "Nombre del contacto.", example = "Maria")
        @Size(min = 1, max = 80) String firstName,

        @Schema(description = "Apellido del contacto.", example = "Lopez")
        @Size(max = 80) String lastName,

        @Email @Size(max = 150) String email,

        @Schema(description = "Teléfono opcional.", example = "+5491112345678")
        @Size(max = 30) String phone,

        @Schema(description = "Empresa del contacto.", example = "Acme")
        @Size(max = 150) String company,

        String notes,

        ContactType type,

        @JsonAlias("funnelStageId") @Positive Long stageId,

        @Positive Long assignedToUserId,

        @Size(max = 50) List<@NotNull @Positive Long> tagIds) {

    @Schema(hidden = true)
    public Long funnelStageId() {
        return stageId;
    }
}
