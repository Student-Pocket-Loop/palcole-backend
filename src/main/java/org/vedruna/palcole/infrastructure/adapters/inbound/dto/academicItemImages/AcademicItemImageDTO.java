package org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** DTO de salida que representa una imagen asociada a un artículo académico. */
@Schema(description = "Imagen asociada a un artículo académico")
@Data
public class AcademicItemImageDTO {

  Integer imageId;
  Integer itemId;
  String imageUrl;
  Integer position;
}
