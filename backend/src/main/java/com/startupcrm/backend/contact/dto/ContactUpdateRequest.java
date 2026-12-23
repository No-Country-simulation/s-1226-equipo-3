package com.startupcrm.backend.contact.dto;

import java.util.List;

import com.startupcrm.backend.contact.ContactType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ContactUpdateRequest", description = "Datos validados para actualizar un contacto. Aún no hay un endpoint REST que consuma este DTO.")
public record ContactUpdateRequest(
		@Schema(description = "Nombre completo, obligatorio, no vacío, hasta 150 caracteres.", example = "Maria Lopez")
		@NotBlank @Size(max = 150) String fullName,
		@Schema(description = "Email opcional, con formato válido, hasta 150 caracteres.", example = "maria@example.com")
		@Email @Size(max = 150) String email,
		@Schema(description = "Teléfono opcional, hasta 30 caracteres.", example = "+5491112345678")
		@Size(max = 30) String phone,
		@Schema(description = "Empresa del contacto, opcional, hasta 150 caracteres.", example = "Acme")
		@Size(max = 150) String company,
		@Schema(description = "Notas opcionales.")
		String notes,
		@Schema(description = "Tipo obligatorio del contacto.", example = "CUSTOMER")
		@NotNull ContactType type,
		@Schema(description = "Identificador positivo de la etapa del funnel.", example = "1")
		@NotNull @Positive Long funnelStageId,
		@Schema(description = "Identificador positivo opcional del responsable.", example = "2")
		@Positive Long assignedToUserId,
		@Schema(description = "Hasta 50 etiquetas; cada etiqueta es obligatoria y admite hasta 80 caracteres.")
		@Size(max = 50) List<@NotBlank @Size(max = 80) String> tags) {
}
