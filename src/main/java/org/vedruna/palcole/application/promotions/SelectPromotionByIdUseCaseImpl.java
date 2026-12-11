package org.vedruna.palcole.application.promotions;

import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.ports.inbound.promotions.SelectPromotionByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Implementación del caso de uso {@link SelectPromotionByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera una promoción por su identificador delegando la consulta
 * en el puerto de salida {@link PromotionStorage}.
 */
public class SelectPromotionByIdUseCaseImpl implements SelectPromotionByIdUseCase {

  /** Puerto de salida para la persistencia de promociones. */
  private final PromotionStorage promotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param promotionStorage puerto de salida para la persistencia de promociones
   */
  public SelectPromotionByIdUseCaseImpl(PromotionStorage promotionStorage) {
    this.promotionStorage = promotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta la promoción mediante {@link PromotionStorage#findPromotionById(Integer)}.
   *
   * @param promotionId identificador de la promoción
   * @return la promoción encontrada
   */
  @Override
  public Promotion selectPromotionById(Integer promotionId) {
    return promotionStorage.findPromotionById(promotionId);
  }
}
