package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface AcademicItemOutConverter {

  @Mapping(source = "student.userId", target = "studentId")
  @Mapping(source = "category.categoryId", target = "categoryId")
  AcademicItem toDomain(AcademicItemEntity academicItemEntity);

  @Mapping(source = "academicItem.itemId", target = "itemId")
  AcademicItemImage toDomain(AcademicItemImageEntity academicItemImageEntity);

  @Mapping(target = "student", ignore = true)
  @Mapping(target = "category", ignore = true)
  @Mapping(target = "conversations", ignore = true)
  @Mapping(target = "favoritedBy", ignore = true)
  @Mapping(target = "images", ignore = true)
  AcademicItemEntity toEntity(AcademicItem academicItem);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<AcademicItem> toAcademicItemPageModel(Page<AcademicItemEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
