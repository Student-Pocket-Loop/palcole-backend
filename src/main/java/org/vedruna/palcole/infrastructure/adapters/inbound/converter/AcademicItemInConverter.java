package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.AcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.InsertAcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.UpdateAcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para los artículos académicos.
 *
 * <p>Traduce entre los DTO de artículo de la API y el modelo de dominio {@link AcademicItem}. En el
 * alta y la actualización se ignoran los campos que no controla el cliente: identificador, autor,
 * fecha de publicación e imágenes, gestionados por el servidor y por los endpoints de imágenes.
 */
@Mapper(componentModel = "spring")
public interface AcademicItemInConverter {

  /**
   * Convierte un artículo académico de dominio en su DTO de respuesta.
   *
   * @param academicItem artículo académico de dominio
   * @return el DTO que se expone a través de la API
   */
  AcademicItemDTO toDto(AcademicItem academicItem);

  /**
   * Convierte los datos de publicación de un artículo, ignorando identificador, fecha de
   * publicación e imágenes, que se completan en el servidor.
   *
   * @param insertAcademicItemDTO datos del nuevo artículo
   * @return el artículo de dominio preparado para persistirse
   */
  @Mapping(target = "itemId", ignore = true)
  @Mapping(target = "publishedAt", ignore = true)
  @Mapping(target = "images", ignore = true)
  AcademicItem toDomainInsert(InsertAcademicItemDTO insertAcademicItemDTO);

  /**
   * Convierte los datos de actualización de un artículo, ignorando identificador, autor, fecha de
   * publicación e imágenes, que no son editables por esta vía.
   *
   * @param updateAcademicItemDTO campos actualizables del artículo
   * @return el artículo de dominio con los cambios a aplicar
   */
  @Mapping(target = "itemId", ignore = true)
  @Mapping(target = "studentId", ignore = true)
  @Mapping(target = "publishedAt", ignore = true)
  @Mapping(target = "images", ignore = true)
  AcademicItem toDomainUpdate(UpdateAcademicItemDTO updateAcademicItemDTO);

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
   * Convierte una página de artículos académicos del dominio en una {@link Page} de {@link
   * AcademicItemDTO}, conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de artículos del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<AcademicItemDTO> toAcademicItemsPage(
      PageModel<AcademicItem> pageModel, PageableModel pageableModel) {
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
