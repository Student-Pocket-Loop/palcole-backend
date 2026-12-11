package org.vedruna.palcole.application.promotions;

import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.modelutils.PromotionSearchCriteria;
import org.vedruna.palcole.domain.ports.inbound.promotions.SelectAllPromotionsUseCase;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Implementación del caso de uso {@link SelectAllPromotionsUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de promociones aplicando los criterios
 * de búsqueda recibidos. La consulta se delega en el puerto de salida {@link PromotionStorage}.
 */
public class SelectAllPromotionsUseCaseImpl implements SelectAllPromotionsUseCase {

  /** Puerto de salida para la persistencia de promociones. */
  private final PromotionStorage promotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param promotionStorage puerto de salida para la persistencia de promociones
   */
  public SelectAllPromotionsUseCaseImpl(PromotionStorage promotionStorage) {
    this.promotionStorage = promotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link PromotionStorage#selectAllPromotions(PageableModel,
   * PromotionSearchCriteria)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @param searchCriteria criterios de búsqueda y filtrado
   * @return página de promociones
   */
  @Override
  public PageModel<Promotion> selectAllPromotions(
      PageableModel pageableModel, PromotionSearchCriteria searchCriteria) {
    return promotionStorage.selectAllPromotions(pageableModel, searchCriteria);
  }
}
