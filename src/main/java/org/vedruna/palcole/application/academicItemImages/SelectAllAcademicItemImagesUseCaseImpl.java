package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/**
 * Implementación del caso de uso {@link SelectAllAcademicItemImagesUseCase}.
 *
 * <p>Servicio de aplicación que recupera todas las imágenes de un artículo académico. La consulta
 * se delega en el puerto de salida {@link AcademicItemImageStorage}.
 */
public class SelectAllAcademicItemImagesUseCaseImpl implements SelectAllAcademicItemImagesUseCase {

  /** Puerto de salida para la persistencia e imágenes de artículos académicos. */
  private final AcademicItemImageStorage academicItemImageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemImageStorage puerto de salida de imágenes de artículos académicos
   */
  public SelectAllAcademicItemImagesUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemImageStorage#selectAllByItemId(Integer)}.
   *
   * @param itemId identificador del artículo académico
   * @return lista de imágenes del artículo, posiblemente vacía
   */
  @Override
  public List<AcademicItemImage> selectAllByItemId(Integer itemId) {
    return academicItemImageStorage.selectAllByItemId(itemId);
  }
}
