package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.categories.CategoryDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.categories.InsertCategoryDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para las categorías académicas.
 *
 * <p>Traduce entre los DTO de categoría de la API y el modelo de dominio {@link Category}, y
 * compone las páginas de resultado de los listados.
 */
@Mapper(componentModel = "spring")
public interface CategoryInConverter {

  /**
   * Convierte una categoría de dominio en su DTO de respuesta.
   *
   * @param category categoría de dominio
   * @return el DTO que se expone a través de la API
   */
  CategoryDTO toDto(Category category);

  /**
   * Convierte los datos de alta/edición de una categoría, ignorando el identificador que gestiona
   * el servidor.
   *
   * @param insertCategoryDTO datos de la categoría
   * @return la categoría de dominio preparada para persistirse
   */
  @Mapping(target = "categoryId", ignore = true)
  Category toDomainInsert(InsertCategoryDTO insertCategoryDTO);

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
   * Convierte una página de categorías del dominio en una {@link Page} de {@link CategoryDTO},
   * conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de categorías del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<CategoryDTO> toCategoriesPage(
      PageModel<Category> pageModel, PageableModel pageableModel) {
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
