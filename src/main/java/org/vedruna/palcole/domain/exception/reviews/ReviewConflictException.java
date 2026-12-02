package org.vedruna.palcole.domain.exception.reviews;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

public class ReviewConflictException extends ResourceAlreadyExistsException {

  public ReviewConflictException(String message) {
    super(message);
  }
}
