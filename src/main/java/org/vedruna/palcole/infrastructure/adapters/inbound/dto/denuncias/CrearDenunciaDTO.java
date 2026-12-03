package org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;

@Schema(description = "Datos necesarios para denunciar un artículo académico")
public record CrearDenunciaDTO(
    @NotNull(message = "El artículo es obligatorio")
        @Schema(description = "Identificador del artículo denunciado", example = "1")
        Integer articuloId,
    @NotNull(message = "El motivo de la denuncia es obligatorio")
        @Schema(description = "Motivo de la denuncia", example = "SPAM")
        MotivoDenuncia motivo,
    @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
        @Schema(
            description = "Descripción adicional",
            example = "El anuncio contiene enlaces no deseados")
        String descripcion) {}
