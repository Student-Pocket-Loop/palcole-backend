package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/** Conversor MapStruct entre {@link CategoryEntity} y el modelo de dominio {@link Category}. */
@Mapper(componentModel = "spring")
public interface CategoryOutConverter {

  /**
   * Convierte una entidad de categoría en su modelo de dominio.
   *
   * @param categoryEntity entidad JPA de la categoría.
   * @return modelo de dominio {@link Category}.
   */
  Category toDomain(CategoryEntity categoryEntity);

  /**
   * Convierte un modelo de dominio de categoría en su entidad JPA.
   *
   * @param category modelo de dominio de la categoría.
   * @return entidad JPA {@link CategoryEntity}.
   */
  @Mapping(target = "promotions", ignore = true)
  @Mapping(target = "academicItems", ignore = true)
  CategoryEntity toEntity(Category category);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<Category> toCategoryPageModel(Page<CategoryEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
