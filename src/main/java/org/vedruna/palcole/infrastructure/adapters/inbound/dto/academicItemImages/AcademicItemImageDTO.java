package org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** DTO de salida que representa una imagen asociada a un artículo académico. */
@Schema(description = "Imagen asociada a un artículo académico")
@Data
public class AcademicItemImageDTO {

  /** Identificador de la imagen del artículo. */
  Integer imageId;

  /** Identificador del artículo asociado. */
  Integer itemId;

  /** URL pública de la imagen que consume el cliente. */
  String imageUrl;

  /** Posición de la imagen dentro de la galería del artículo. */
  Integer position;
}
