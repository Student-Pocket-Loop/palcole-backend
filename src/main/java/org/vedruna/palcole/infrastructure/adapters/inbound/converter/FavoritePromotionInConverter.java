package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favoritePromotions.FavoritePromotionDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favoritePromotions.InsertFavoritePromotionDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para las promociones favoritas.
 *
 * <p>Traduce entre los DTO de favorito de promoción de la API y el modelo de dominio {@link
 * FavoritePromotion}, y compone las páginas de resultado de los listados.
 */
@Mapper(componentModel = "spring")
public interface FavoritePromotionInConverter {

  /**
   * Convierte una promoción favorita de dominio en su DTO de respuesta.
   *
   * @param favoritePromotion promoción favorita de dominio
   * @return el DTO que se expone a través de la API
   */
  FavoritePromotionDTO toDto(FavoritePromotion favoritePromotion);

  /**
   * Convierte los identificadores de usuario y promoción en el modelo de dominio del favorito.
   *
   * @param insertFavoritePromotionDTO datos del favorito a crear
   * @return la promoción favorita de dominio preparada para persistirse
   */
  FavoritePromotion toDomainInsert(InsertFavoritePromotionDTO insertFavoritePromotionDTO);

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
   * Convierte una página de promociones favoritas del dominio en una {@link Page} de {@link
   * FavoritePromotionDTO}, conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de promociones favoritas del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<FavoritePromotionDTO> toFavoritePromotionsPage(
      PageModel<FavoritePromotion> pageModel, PageableModel pageableModel) {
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
