package org.vedruna.palcole.infrastructure.adapters.inbound.dto.promotions;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

/** DTO de entrada con los datos necesarios para crear o actualizar una promoción. */
@Schema(description = "Datos requeridos para crear o actualizar una promoción")
@Data
public class InsertPromotionDTO {

  /** Identificador de la categoría del recurso. */
  @Schema(
      description = "Identificador de la categoría asociada a la promoción",
      example = "1",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer categoryId;

  /** Título visible del recurso en el catálogo. */
  @Schema(
      description = "Título llamativo de la promoción (máximo 150 caracteres)",
      example = "20% de descuento en mochilas escolares",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El campo no puede estar vacio")
  @Size(max = 150, message = "El texto no puede superar los 150 caracteres")
  String title;

  /** Descripción que acompaña a la publicación en el catálogo. */
  @Schema(
      description = "Descripción detallada de las condiciones de la promoción",
      example = "Oferta válida para mochilas seleccionadas hasta fin de existencias.")
  String description;

  /** Precio antes de aplicar la promoción. */
  @Schema(
      description = "Precio original del artículo antes del descuento",
      example = "45.00",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
  @Digits(integer = 6, fraction = 2, message = "Formato de precio no válido")
  BigDecimal originalPrice;

  /** Precio final con el descuento aplicado. */
  @Schema(
      description = "Precio final rebajado tras aplicar la promoción",
      example = "36.00",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
  @Digits(integer = 6, fraction = 2, message = "Formato de precio no válido")
  BigDecimal discountPrice;

  /** Porcentaje de descuento sobre el precio original. */
  @Schema(
      description = "Porcentaje de descuento aplicado (entre 0 y 100)",
      example = "20",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  @Min(value = 0, message = "El porcentaje no puede ser negativo")
  @Max(value = 100, message = "El porcentaje no puede superar 100")
  Integer discountPercentage;

  /** Código utilizado para canjear la promoción, si se ha definido. */
  @Schema(
      description = "Código promocional opcional para canjear el descuento (máximo 50 caracteres)",
      example = "VUELTAALCOLE20")
  @Size(max = 50, message = "El texto no puede superar los 50 caracteres")
  String promoCode;

  /** Primer día de vigencia de la promoción. */
  @Schema(
      description = "Fecha de inicio de vigencia de la promoción",
      example = "2026-09-01",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  LocalDate startDate;

  /** Último día de vigencia de la promoción. */
  @Schema(
      description = "Fecha de finalización de la promoción",
      example = "2026-09-30",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  LocalDate endDate;
}
