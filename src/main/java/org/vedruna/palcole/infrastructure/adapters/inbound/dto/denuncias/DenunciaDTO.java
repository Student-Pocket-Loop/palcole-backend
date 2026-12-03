package org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;

@Schema(description = "Denuncia con datos resumidos del denunciante y del artículo")
public record DenunciaDTO(
    Integer denunciaId,
    Integer denuncianteId,
    String nombreDenunciante,
    String emailDenunciante,
    Integer articuloId,
    String tituloArticulo,
    String descripcionArticulo,
    Integer propietarioArticuloId,
    MotivoDenuncia motivo,
    String descripcion,
    EstadoDenuncia estado,
    String notaAdministrador,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaActualizacion) {}
