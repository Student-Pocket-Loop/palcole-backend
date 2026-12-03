package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;

@Mapper(componentModel = "spring")
public interface AcademicItemImageOutConverter {

  @Mapping(source = "academicItem.itemId", target = "itemId")
  AcademicItemImage toDomain(AcademicItemImageEntity academicItemImageEntity);

  @Mapping(target = "academicItem", ignore = true)
  AcademicItemImageEntity toEntity(AcademicItemImage academicItemImage);
}
