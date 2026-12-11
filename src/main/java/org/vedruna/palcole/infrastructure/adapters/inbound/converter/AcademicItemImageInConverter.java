package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages.AcademicItemImageDTO;

/**
 * Converter MapStruct del adaptador de entrada para las imágenes de artículos académicos.
 *
 * <p>Traduce el modelo de dominio {@link AcademicItemImage} a su DTO de respuesta para los
 * endpoints de consulta de imágenes.
 */
@Mapper(componentModel = "spring")
public interface AcademicItemImageInConverter {
  /**
   * Convierte una imagen de artículo de dominio en su DTO de respuesta.
   *
   * @param academicItemImage imagen de dominio
   * @return el DTO que se expone a través de la API
   */
  AcademicItemImageDTO toDto(AcademicItemImage academicItemImage);
}
