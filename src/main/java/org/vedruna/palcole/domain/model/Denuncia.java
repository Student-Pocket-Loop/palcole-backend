package org.vedruna.palcole.domain.model;

import java.time.LocalDateTime;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;

public record Denuncia(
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
