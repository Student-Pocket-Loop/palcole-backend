package org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;

@Schema(description = "Actualización del estado de una denuncia")
public record ActualizarEstadoDenunciaDTO(
    @NotNull(message = "El estado de la denuncia es obligatorio")
        @Schema(description = "Nuevo estado", example = "RESUELTA")
        EstadoDenuncia estado,
    @Size(max = 2000, message = "La nota no puede superar los 2000 caracteres")
        @Schema(description = "Nota interna del administrador")
        String notaAdministrador) {}
