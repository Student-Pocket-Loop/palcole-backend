package org.vedruna.palcole.domain.modelutils;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PromotionSearchCriteria {
  private Integer minDiscountPercentage;
  private Integer maxDiscountPercentage;
  private BigDecimal minDiscountAmount;
  private BigDecimal maxDiscountAmount;
  private Integer categoryId;

  public boolean isEmpty() {
    return minDiscountPercentage == null
        && maxDiscountPercentage == null
        && minDiscountAmount == null
        && maxDiscountAmount == null
        && categoryId == null;
  }
}
