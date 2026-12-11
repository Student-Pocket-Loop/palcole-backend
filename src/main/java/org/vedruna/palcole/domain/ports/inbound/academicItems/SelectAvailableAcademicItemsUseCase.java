package org.vedruna.palcole.domain.ports.inbound.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar artículos académicos disponibles para un estudiante concreto.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que alimenta la vista de
 * marketplace: devuelve únicamente artículos comprables y excluye los publicados por el propio
 * estudiante que realiza la consulta.
 */
public interface SelectAvailableAcademicItemsUseCase {
  /**
   * Obtiene una página de artículos disponibles que cumplen los criterios de búsqueda.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @param searchCriteria filtros opcionales por rango de precio, estado de venta y categoría
   * @param excludedStudentId identificador del estudiante cuyos artículos se excluyen del
   *     resultado; si es {@code null} no se excluye a ningún estudiante
   * @return la página de artículos disponibles junto con sus metadatos de paginación
   */
  PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId);
}
