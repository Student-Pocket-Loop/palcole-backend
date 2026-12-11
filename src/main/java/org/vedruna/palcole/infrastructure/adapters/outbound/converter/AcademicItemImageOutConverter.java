package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;

/**
 * Conversor MapStruct entre {@link AcademicItemImageEntity} y el modelo de dominio {@link
 * AcademicItemImage}.
 */
@Mapper(componentModel = "spring")
public interface AcademicItemImageOutConverter {

  /**
   * Convierte una entidad de imagen de artículo académico en su modelo de dominio.
   *
   * @param academicItemImageEntity entidad JPA de la imagen.
   * @return modelo de dominio {@link AcademicItemImage}.
   */
  @Mapping(source = "academicItem.itemId", target = "itemId")
  AcademicItemImage toDomain(AcademicItemImageEntity academicItemImageEntity);

  /**
   * Convierte un modelo de dominio de imagen de artículo académico en su entidad JPA.
   *
   * @param academicItemImage modelo de dominio de la imagen.
   * @return entidad JPA {@link AcademicItemImageEntity}.
   */
  @Mapping(target = "academicItem", ignore = true)
  AcademicItemImageEntity toEntity(AcademicItemImage academicItemImage);
}
