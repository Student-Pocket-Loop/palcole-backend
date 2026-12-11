package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/**
 * Implementación del caso de uso {@link NewAcademicItemImageUseCase}.
 *
 * <p>Servicio de aplicación que añade una o varias imágenes a un artículo académico existente. La
 * subida de ficheros y la persistencia se delegan en el puerto de salida {@link
 * AcademicItemImageStorage}.
 */
public class NewAcademicItemImageUseCaseImpl implements NewAcademicItemImageUseCase {

  /** Puerto de salida para la persistencia e imágenes de artículos académicos. */
  private final AcademicItemImageStorage academicItemImageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemImageStorage puerto de salida de imágenes de artículos académicos
   */
  public NewAcademicItemImageUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemImageStorage#insertImages}. El límite de imágenes por artículo
   * se valida en el caso de uso que compone la creación completa.
   *
   * @param itemId identificador del artículo académico al que pertenecen las imágenes
   * @param imageUploads imágenes a añadir
   * @return las imágenes persistidas
   */
  @Override
  public List<AcademicItemImage> newImages(
      Integer itemId, List<AcademicItemImageUpload> imageUploads) {
    return academicItemImageStorage.insertImages(itemId, imageUploads);
  }
}
