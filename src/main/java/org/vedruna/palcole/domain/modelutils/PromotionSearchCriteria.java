package org.vedruna.palcole.domain.modelutils;

import java.math.BigDecimal;
import lombok.Data;

/**
 * Criterios de búsqueda y filtrado de promociones.
 *
 * <p>Agrupa los filtros opcionales por porcentaje de descuento, importe descontado y categoría. Los
 * filtros nulos no se aplican, de modo que un criterio sin valores devuelve todas las promociones.
 * Los accesores se generan con Lombok.
 */
@Data
public class PromotionSearchCriteria {
  /** Porcentaje mínimo de descuento que debe tener la promoción; nulo si no se filtra. */
  private Integer minDiscountPercentage;

  /** Porcentaje máximo de descuento que debe tener la promoción; nulo si no se filtra. */
  private Integer maxDiscountPercentage;

  /** Importe mínimo descontado por la promoción; nulo si no se filtra. */
  private BigDecimal minDiscountAmount;

  /** Importe máximo descontado por la promoción; nulo si no se filtra. */
  private BigDecimal maxDiscountAmount;

  /** Identificador de la categoría de la promoción; nulo si no se filtra. */
  private Integer categoryId;

  /**
   * Indica si no se ha definido ningún filtro.
   *
   * @return {@code true} si todos los criterios son nulos; {@code false} si hay al menos uno
   */
  public boolean isEmpty() {
    return minDiscountPercentage == null
        && maxDiscountPercentage == null
        && minDiscountAmount == null
        && maxDiscountAmount == null
        && categoryId == null;
  }
}
