package org.vedruna.palcole.domain.ports.inbound.promotions;

import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.modelutils.PromotionSearchCriteria;

/**
 * Puerto de entrada para listar promociones con paginación y filtros de búsqueda.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que devuelve las promociones que
 * cumplen los criterios indicados, con sus metadatos de paginación.
 */
public interface SelectAllPromotionsUseCase {
  /**
   * Obtiene una página de promociones que cumplen los criterios de búsqueda.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @param searchCriteria filtros opcionales por rango de porcentaje de descuento, rango de importe
   *     descontado y categoría; si está vacío no se aplica ningún filtro
   * @return la página de promociones encontradas junto con sus metadatos de paginación
   */
  PageModel<Promotion> selectAllPromotions(
      PageableModel pageableModel, PromotionSearchCriteria searchCriteria);
}
