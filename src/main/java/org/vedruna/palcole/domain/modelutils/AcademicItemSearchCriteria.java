package org.vedruna.palcole.domain.modelutils;

import java.math.BigDecimal;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

@Data
public class AcademicItemSearchCriteria {
  private String query;
  private BigDecimal minPrice;
  private BigDecimal maxPrice;
  private SaleStatus saleStatus;
  private Integer categoryId;
  private ItemCondition itemCondition;
  private ListingType listingType;

  public boolean isEmpty() {
    return (query == null || query.isBlank())
        && minPrice == null
        && maxPrice == null
        && saleStatus == null
        && categoryId == null
        && itemCondition == null
        && listingType == null;
  }
}
