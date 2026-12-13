package org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages.AcademicItemImageDTO;

/** DTO de salida con la representación completa de un artículo académico y sus imágenes. */
@Schema(description = "Representación de un artículo académico publicado en la plataforma")
@Data
public class AcademicItemDTO {

  /** Identificador del artículo asociado. */
  @Schema(
      description = "Identificador único del artículo académico",
      example = "10",
      accessMode = Schema.AccessMode.READ_ONLY)
  Integer itemId;

  /** Identificador del estudiante que publica el artículo. */
  @Schema(description = "Identificador del estudiante propietario del anuncio", example = "5")
  Integer studentId;

  /** Identificador de la categoría del recurso. */
  @Schema(description = "Identificador de la categoría académica a la que pertenece", example = "2")
  Integer categoryId;

  /** Título visible del recurso en el catálogo. */
  @Schema(
      description = "Título descriptivo del artículo",
      example = "Libro Matemáticas 2º Bachillerato SM")
  String title;

  /** Descripción que acompaña a la publicación en el catálogo. */
  @Schema(
      description = "Descripción detallada del estado, edición o contenido del artículo",
      example = "En muy buen estado, sin subrayar y con el código digital sin usar.")
  String description;

  /** Importe de venta anunciado para el artículo. */
  @Schema(
      description = "Precio del artículo en euros (0.00 si es donación o intercambio)",
      example = "18.50")
  BigDecimal price;

  /** Estado de conservación declarado para el artículo. */
  @Schema(description = "Estado físico de conservación del artículo")
  ItemCondition itemCondition;

  /** Modalidad de publicación del artículo. */
  @Schema(description = "Tipo de publicación (venta, intercambio, donación, etc.)")
  ListingType listingType;

  /** Disponibilidad del artículo para el mercadillo. */
  @Schema(description = "Estado actual de disponibilidad del anuncio")
  SaleStatus saleStatus;

  /** Fecha y hora en que se publicó el artículo. */
  @Schema(
      description = "Fecha y hora de publicación del artículo",
      example = "2026-11-23T19:00:00",
      accessMode = Schema.AccessMode.READ_ONLY)
  LocalDateTime publishedAt;

  /** Imágenes asociadas al artículo en el catálogo. */
  @Schema(description = "Imágenes del artículo ordenadas por la posición seleccionada")
  List<AcademicItemImageDTO> images;
}
