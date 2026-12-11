package org.vedruna.palcole.application.academicItemImages;

import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/**
 * Implementación del caso de uso {@link DeleteAcademicItemImageUseCase}.
 *
 * <p>Servicio de aplicación que elimina una imagen de un artículo académico. El borrado del
 * registro y del fichero remoto se delega en el puerto de salida {@link AcademicItemImageStorage}.
 */
public class DeleteAcademicItemImageUseCaseImpl implements DeleteAcademicItemImageUseCase {

  /** Puerto de salida para la persistencia e imágenes de artículos académicos. */
  private final AcademicItemImageStorage academicItemImageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemImageStorage puerto de salida de imágenes de artículos académicos
   */
  public DeleteAcademicItemImageUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link AcademicItemImageStorage#deleteImage(Integer, Integer)}, que comprueba la
   * pertenencia de la imagen al artículo antes de borrarla.
   *
   * @param itemId identificador del artículo académico
   * @param imageId identificador de la imagen a eliminar
   */
  @Override
  public void deleteImage(Integer itemId, Integer imageId) {
    academicItemImageStorage.deleteImage(itemId, imageId);
  }
}
