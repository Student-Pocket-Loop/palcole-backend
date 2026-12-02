package org.vedruna.palcole.domain.exception.marketplace;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

public class MarketplaceTransactionConflictException extends ResourceAlreadyExistsException {

  public MarketplaceTransactionConflictException(String message) {
    super(message);
  }
}
