package org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

/** DTO de entrada con los datos necesarios para publicar un nuevo artículo académico. */
@Schema(description = "Datos requeridos para publicar un nuevo artículo académico")
@Data
public class InsertAcademicItemDTO {

  /** Identificador del estudiante que publica el artículo. */
  @Schema(
      description = "Identificador del estudiante que publica el artículo",
      example = "5",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer studentId;

  /** Identificador de la categoría del recurso. */
  @Schema(
      description = "Identificador de la categoría académica del artículo",
      example = "2",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer categoryId;

  /** Título visible del recurso en el catálogo. */
  @Schema(
      description = "Título descriptivo del artículo (máximo 150 caracteres)",
      example = "Libro Matemáticas 2º Bachillerato SM",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El campo no puede estar vacio")
  @Size(max = 150, message = "El texto no puede superar los 150 caracteres")
  String title;

  /** Descripción que acompaña a la publicación en el catálogo. */
  @Schema(
      description = "Descripción detallada del estado y características del artículo",
      example = "En muy buen estado, sin subrayar y con el código digital sin usar.",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El campo no puede estar vacio")
  String description;

  /** Importe de venta anunciado para el artículo. */
  @Schema(description = "Precio del artículo en euros (mínimo 0.00)", example = "18.50")
  @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
  @Digits(integer = 6, fraction = 2, message = "Formato de precio no válido")
  BigDecimal price;

  /** Estado de conservación declarado para el artículo. */
  @Schema(
      description = "Estado físico de conservación del artículo",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  ItemCondition itemCondition;

  /** Modalidad de publicación del artículo. */
  @Schema(description = "Modalidad de publicación del artículo (venta, intercambio, etc.)")
  ListingType listingType;

  /** Disponibilidad del artículo para el mercadillo. */
  @Schema(
      description =
          "El artículo comienza siempre disponible; este estado se gestiona en el flujo de reserva",
      accessMode = Schema.AccessMode.READ_ONLY)
  SaleStatus saleStatus;
}
