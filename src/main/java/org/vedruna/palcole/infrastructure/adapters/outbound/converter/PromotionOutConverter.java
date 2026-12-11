package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.PromotionEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/** Conversor MapStruct entre {@link PromotionEntity} y el modelo de dominio {@link Promotion}. */
@Mapper(componentModel = "spring")
public interface PromotionOutConverter {

  /**
   * Convierte una entidad de promoción en su modelo de dominio.
   *
   * @param promotionEntity entidad JPA de la promoción.
   * @return modelo de dominio {@link Promotion}.
   */
  @Mapping(source = "category.categoryId", target = "categoryId")
  Promotion toDomain(PromotionEntity promotionEntity);

  /**
   * Convierte un modelo de dominio de promoción en su entidad JPA.
   *
   * @param promotion modelo de dominio de la promoción.
   * @return entidad JPA {@link PromotionEntity}.
   */
  @Mapping(target = "category", ignore = true)
  @Mapping(target = "favoritedBy", ignore = true)
  PromotionEntity toEntity(Promotion promotion);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<Promotion> toPromotionPageModel(Page<PromotionEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
