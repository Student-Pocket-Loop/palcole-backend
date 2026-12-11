package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.modelutils.PromotionSearchCriteria;

/** Puerto de salida para el almacenamiento y consulta de promociones. */
public interface PromotionStorage {

  /**
   * Obtiene una página de promociones aplicando criterios de búsqueda.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @param searchCriteria criterios opcionales de filtrado.
   * @return página de promociones.
   */
  PageModel<Promotion> selectAllPromotions(
      PageableModel pageableModel, PromotionSearchCriteria searchCriteria);

  /**
   * Busca una promoción por su identificador.
   *
   * @param promotionId identificador de la promoción.
   * @return la promoción encontrada.
   */
  Promotion findPromotionById(Integer promotionId);

  /**
   * Actualiza una promoción existente.
   *
   * @param promotionId identificador de la promoción a actualizar.
   * @param newPromotion nuevos datos de la promoción.
   * @return la promoción actualizada.
   */
  Promotion updatePromotion(Integer promotionId, Promotion newPromotion);

  /**
   * Registra una nueva promoción.
   *
   * @param newPromotion datos de la promoción a crear.
   * @return la promoción creada.
   */
  Promotion insertPromotion(Promotion newPromotion);

  /**
   * Elimina una promoción por su identificador.
   *
   * @param promotionId identificador de la promoción a eliminar.
   */
  void deletePromotion(Integer promotionId);
}
