package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Conversor MapStruct entre {@link FavoriteItemEntity} y el modelo de dominio {@link FavoriteItem}.
 */
@Mapper(componentModel = "spring")
public interface FavoriteItemOutConverter {

  /**
   * Convierte una entidad de artículo favorito en su modelo de dominio.
   *
   * @param favoriteItemEntity entidad JPA del artículo favorito.
   * @return modelo de dominio {@link FavoriteItem}.
   */
  FavoriteItem toDomain(FavoriteItemEntity favoriteItemEntity);

  /**
   * Convierte un modelo de dominio de artículo favorito en su entidad JPA.
   *
   * @param favoriteItem modelo de dominio del artículo favorito.
   * @return entidad JPA {@link FavoriteItemEntity}.
   */
  FavoriteItemEntity toEntity(FavoriteItem favoriteItem);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<FavoriteItem> toFavoriteItemPageModel(Page<FavoriteItemEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
