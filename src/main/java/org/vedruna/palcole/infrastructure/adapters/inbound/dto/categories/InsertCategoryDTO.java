package org.vedruna.palcole.infrastructure.adapters.inbound.dto.categories;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** DTO de entrada con los datos necesarios para crear o actualizar una categoría académica. */
@Schema(description = "Datos requeridos para crear o actualizar una categoría académica")
@Data
public class InsertCategoryDTO {

  /** Nombre visible de la categoría. */
  @Schema(
      description = "Nombre único de la categoría (máximo 100 caracteres)",
      example = "Libros de texto",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El nombre no puede estar vacio")
  @Size(max = 100, message = "El texto no puede superar los 100 caracteres")
  String name;
}
