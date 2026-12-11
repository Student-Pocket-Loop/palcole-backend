package org.vedruna.palcole.application.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.UpdateAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/**
 * Implementación del caso de uso {@link UpdateAcademicItemImageUseCase}.
 *
 * <p>Servicio de aplicación que reemplaza el contenido de una imagen asociada a un artículo
 * académico. La sustitución del fichero y la actualización del registro se delegan en el puerto de
 * salida {@link AcademicItemImageStorage}.
 */
public class UpdateAcademicItemImageUseCaseImpl implements UpdateAcademicItemImageUseCase {

  /** Puerto de salida para la persistencia e imágenes de artículos académicos. */
  private final AcademicItemImageStorage academicItemImageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemImageStorage puerto de salida de imágenes de artículos académicos
   */
  public UpdateAcademicItemImageUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemImageStorage#updateImage}, que comprueba que la imagen
   * pertenezca al artículo indicado.
   *
   * @param itemId identificador del artículo académico
   * @param imageId identificador de la imagen a actualizar
   * @param imageUpload nuevos datos de la imagen
   * @return la imagen actualizada
   */
  @Override
  public AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload) {
    return academicItemImageStorage.updateImage(itemId, imageId, imageUpload);
  }
}
