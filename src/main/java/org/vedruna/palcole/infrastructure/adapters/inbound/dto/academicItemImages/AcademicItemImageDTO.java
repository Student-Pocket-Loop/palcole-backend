package org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Imagen asociada a un artículo académico")
@Data
public class AcademicItemImageDTO {

  Integer imageId;
  Integer itemId;
  String imageUrl;
  Integer position;
}
