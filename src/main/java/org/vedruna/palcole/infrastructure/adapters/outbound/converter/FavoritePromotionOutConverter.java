package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoritePromotionEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Conversor MapStruct entre {@link FavoritePromotionEntity} y el modelo de dominio {@link
 * FavoritePromotion}.
 */
@Mapper(componentModel = "spring")
public interface FavoritePromotionOutConverter {

  /**
   * Convierte una entidad de promoción favorita en su modelo de dominio.
   *
   * @param favoritePromotionEntity entidad JPA de la promoción favorita.
   * @return modelo de dominio {@link FavoritePromotion}.
   */
  @Mapping(target = "favoriteId", ignore = true)
  FavoritePromotion toDomain(FavoritePromotionEntity favoritePromotionEntity);

  /**
   * Convierte un modelo de dominio de promoción favorita en su entidad JPA.
   *
   * @param favoritePromotion modelo de dominio de la promoción favorita.
   * @return entidad JPA {@link FavoritePromotionEntity}.
   */
  FavoritePromotionEntity toEntity(FavoritePromotion favoritePromotion);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<FavoritePromotion> toFavoritePromotionPageModel(
      Page<FavoritePromotionEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
