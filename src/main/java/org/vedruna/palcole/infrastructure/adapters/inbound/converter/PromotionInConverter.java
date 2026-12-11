package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.promotions.InsertPromotionDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.promotions.PromotionDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para las promociones.
 *
 * <p>Traduce entre los DTO de promoción de la API y el modelo de dominio {@link Promotion}, y
 * compone las páginas de resultado para los endpoints de consulta.
 */
@Mapper(componentModel = "spring")
public interface PromotionInConverter {

  /**
   * Convierte una promoción de dominio en su DTO de respuesta.
   *
   * @param promotion promoción de dominio
   * @return el DTO que se expone a través de la API
   */
  PromotionDTO toDto(Promotion promotion);

  /**
   * Convierte los datos de alta/edición de una promoción, ignorando el identificador que gestiona
   * el servidor.
   *
   * @param insertPromotionDTO datos de la promoción
   * @return la promoción de dominio preparada para persistirse
   */
  @Mapping(target = "promotionId", ignore = true)
  Promotion toDomainInsert(InsertPromotionDTO insertPromotionDTO);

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
   * Convierte una página de promociones del dominio en una {@link Page} de {@link PromotionDTO},
   * conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de promociones del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<PromotionDTO> toPromotionsPage(
      PageModel<Promotion> pageModel, PageableModel pageableModel) {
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
