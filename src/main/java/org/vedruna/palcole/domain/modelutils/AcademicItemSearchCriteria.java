package org.vedruna.palcole.domain.modelutils;

import java.math.BigDecimal;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

@Data
public class AcademicItemSearchCriteria {
  private BigDecimal minPrice;
  private BigDecimal maxPrice;
  private SaleStatus saleStatus;
  private Integer categoryId;

  public boolean isEmpty() {
    return minPrice == null && maxPrice == null && saleStatus == null && categoryId == null;
  }
}
