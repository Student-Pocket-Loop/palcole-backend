package org.vedruna.palcole.domain.exception.reviews;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

public class ReviewNotFoundException extends ResourceNotFoundException {

  public ReviewNotFoundException(Integer reviewId) {
    super("No se encuentra la valoración con id: " + reviewId);
  }
}
