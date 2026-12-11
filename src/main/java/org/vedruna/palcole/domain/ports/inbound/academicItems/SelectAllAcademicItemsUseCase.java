package org.vedruna.palcole.domain.ports.inbound.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar artículos académicos con paginación y filtros de búsqueda.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que devuelve el catálogo completo
 * que cumple los criterios indicados, sin excluir artículos por su estado de venta ni por su
 * propietario.
 */
public interface SelectAllAcademicItemsUseCase {
  /**
   * Obtiene una página de artículos académicos que cumplen los criterios de búsqueda.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @param searchCriteria filtros opcionales por rango de precio, estado de venta y categoría; si
   *     está vacío no se aplica ningún filtro
   * @return la página de artículos encontrados junto con sus metadatos de paginación
   */
  PageModel<AcademicItem> selectAllAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria);
}
