package com.startupcrm.backend.contact.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.startupcrm.backend.contact.ContactType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(name = "ContactCreateRequest", description = "Datos validados para crear un contacto.")
public record ContactCreateRequest(
        @Schema(description = "Nombre del contacto.", example = "Maria")
        @NotBlank @Size(max = 80) String firstName,

        @Schema(description = "Apellido del contacto.", example = "Lopez")
        @Size(max = 80) String lastName,

        @Email @Size(max = 150) String email,

        @Schema(description = "Teléfono opcional.", example = "+5491112345678")
        @Size(max = 30) String phone,

        @Schema(description = "Empresa del contacto.", example = "Acme")
        @Size(max = 150) String company,

        String notes,

        @Schema(description = "Tipo de contacto.", example = "LEAD")
        @NotNull ContactType type,

        @Schema(description = "Identificador de la etapa del funnel.", example = "1")
        @JsonAlias("funnelStageId") @NotNull @Positive Long stageId,

        @Schema(description = "Identificador del usuario responsable.", example = "2")
        @Positive Long assignedToUserId,

        @Schema(description = "Identificadores de las etiquetas.")
        @Size(max = 50) List<@NotNull @Positive Long> tagIds) {

    @Schema(hidden = true)
    public Long funnelStageId() {
        return stageId;
    }
}
