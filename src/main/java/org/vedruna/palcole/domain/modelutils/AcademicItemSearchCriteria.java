package org.vedruna.palcole.domain.modelutils;

import java.math.BigDecimal;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

/**
 * Criterios de búsqueda y filtrado de artículos académicos.
 *
 * <p>Agrupa los filtros opcionales por rango de precio, estado de venta y categoría. Los filtros
 * nulos no se aplican, de modo que un criterio sin valores devuelve todos los artículos. Los
 * accesores se generan con Lombok.
 */
@Data
public class AcademicItemSearchCriteria {
  /** Precio mínimo del artículo; nulo si no se filtra. */
  private BigDecimal minPrice;

  /** Precio máximo del artículo; nulo si no se filtra. */
  private BigDecimal maxPrice;

  /** Estado de venta que debe tener el artículo; nulo si no se filtra. */
  private SaleStatus saleStatus;

  /** Identificador de la categoría a la que debe pertenecer el artículo; nulo si no se filtra. */
  private Integer categoryId;

  /**
   * Indica si no se ha definido ningún filtro.
   *
   * @return {@code true} si todos los criterios son nulos; {@code false} si hay al menos uno
   */
  public boolean isEmpty() {
    return minPrice == null && maxPrice == null && saleStatus == null && categoryId == null;
  }
}
