package org.vedruna.palcole.domain.exception.marketplace;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

public class MarketplaceTransactionNotFoundException extends ResourceNotFoundException {

  public MarketplaceTransactionNotFoundException(Integer transactionId) {
    super("No se encuentra la transacción con id: " + transactionId);
  }
}
