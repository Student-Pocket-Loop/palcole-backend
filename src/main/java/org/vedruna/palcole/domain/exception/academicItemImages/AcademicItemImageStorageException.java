package org.vedruna.palcole.domain.exception.academicItemImages;

/** La operación sobre el proveedor de almacenamiento de imágenes no se pudo completar. */
public class AcademicItemImageStorageException extends IllegalStateException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public AcademicItemImageStorageException(String message) {
    super(message);
  }

  /**
   * Crea la excepción y conserva la causa original.
   *
   * @param message detalle de la operación rechazada
   * @param cause error original que provocó el fallo
   */
  public AcademicItemImageStorageException(String message, Throwable cause) {
    super(message, cause);
  }
}
