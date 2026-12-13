package org.vedruna.palcole.infrastructure.adapters.inbound.dto.categories;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** DTO de salida que representa una categoría académica. */
@Schema(description = "Representación de una categoría académica")
@Data
public class CategoryDTO {

  /** Identificador de la categoría del recurso. */
  @Schema(
      description = "Identificador único de la categoría",
      example = "1",
      accessMode = Schema.AccessMode.READ_ONLY)
  Integer categoryId;

  /** Nombre visible de la categoría. */
  @Schema(description = "Nombre descriptivo de la categoría", example = "Libros de texto")
  String name;
}
