package org.vedruna.palcole.infrastructure.adapters.inbound.dto.promotions;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

/** DTO de salida que representa una promoción o descuento registrado en la plataforma. */
@Schema(description = "Representación de una promoción o descuento registrado en la plataforma")
@Data
public class PromotionDTO {

  /** Identificador de la promoción asociada. */
  @Schema(
      description = "Identificador único de la promoción",
      example = "5",
      accessMode = Schema.AccessMode.READ_ONLY)
  Integer promotionId;

  /** Identificador de la categoría del recurso. */
  @Schema(description = "Identificador de la categoría asociada a la promoción", example = "1")
  Integer categoryId;

  /** Título visible del recurso en el catálogo. */
  @Schema(
      description = "Título de la promoción",
      example = "20% de descuento en mochilas escolares")
  String title;

  /** Descripción que acompaña a la publicación en el catálogo. */
  @Schema(
      description = "Descripción detallada de la promoción y sus condiciones",
      example = "Oferta válida para mochilas seleccionadas hasta fin de existencias.")
  String description;

  /** Precio antes de aplicar la promoción. */
  @Schema(description = "Precio original antes del descuento", example = "45.00")
  BigDecimal originalPrice;

  /** Precio final con el descuento aplicado. */
  @Schema(description = "Precio final rebajado tras aplicar la promoción", example = "36.00")
  BigDecimal discountPrice;

  /** Porcentaje de descuento sobre el precio original. */
  @Schema(description = "Porcentaje de descuento aplicado", example = "20")
  Integer discountPercentage;

  /** Código utilizado para canjear la promoción, si se ha definido. */
  @Schema(description = "Código promocional para canjear el descuento", example = "VUELTAALCOLE20")
  String promoCode;

  /** Primer día de vigencia de la promoción. */
  @Schema(description = "Fecha de inicio de vigencia de la promoción", example = "2026-09-01")
  LocalDate startDate;

  /** Último día de vigencia de la promoción. */
  @Schema(description = "Fecha de finalización de la promoción", example = "2026-09-30")
  LocalDate endDate;
}
