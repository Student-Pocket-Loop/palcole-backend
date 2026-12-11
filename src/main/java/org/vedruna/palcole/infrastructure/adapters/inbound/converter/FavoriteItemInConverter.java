package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem.FavoriteItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem.InsertFavoriteItemDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para los artículos favoritos.
 *
 * <p>Traduce entre los DTO de favorito de artículo de la API y el modelo de dominio {@link
 * FavoriteItem}, y compone las páginas de resultado de los listados.
 */
@Mapper(componentModel = "spring")
public interface FavoriteItemInConverter {

  /**
   * Convierte un artículo favorito de dominio en su DTO de respuesta.
   *
   * @param favoriteItem artículo favorito de dominio
   * @return el DTO que se expone a través de la API
   */
  FavoriteItemDTO toDto(FavoriteItem favoriteItem);

  /**
   * Convierte los identificadores de usuario y artículo en el modelo de dominio del favorito.
   *
   * @param insertFavoriteItemDTO datos del favorito a crear
   * @return el artículo favorito de dominio preparado para persistirse
   */
  FavoriteItem toDomainInsert(InsertFavoriteItemDTO insertFavoriteItemDTO);

  /**
   * Adapta la paginación de Spring Data al modelo de paginación del dominio.
   *
   * @param pageable paginación recibida en la petición HTTP
   * @return el modelo de paginación del dominio
   */
  public default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  /**
   * Convierte una página de artículos favoritos del dominio en una {@link Page} de {@link
   * FavoriteItemDTO}, conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de artículos favoritos del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<FavoriteItemDTO> toFavoriteItemsPage(
      PageModel<FavoriteItem> pageModel, PageableModel pageableModel) {
    PageRequest pr =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(
        pageModel.getContent().stream().map(this::toDto).toList(),
        pr,
        pageModel.getTotalElements());
  }
}
