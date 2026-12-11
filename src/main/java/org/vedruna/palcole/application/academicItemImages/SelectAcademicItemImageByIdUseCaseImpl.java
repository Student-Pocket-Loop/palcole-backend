package org.vedruna.palcole.application.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAcademicItemImageByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/**
 * Implementación del caso de uso {@link SelectAcademicItemImageByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera una imagen concreta de un artículo académico, validando la
 * pertenencia mediante la pareja de identificadores. La consulta se delega en el puerto de salida
 * {@link AcademicItemImageStorage}.
 */
public class SelectAcademicItemImageByIdUseCaseImpl implements SelectAcademicItemImageByIdUseCase {

  /** Puerto de salida para la persistencia e imágenes de artículos académicos. */
  private final AcademicItemImageStorage academicItemImageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemImageStorage puerto de salida de imágenes de artículos académicos
   */
  public SelectAcademicItemImageByIdUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemImageStorage#findById(Integer, Integer)}, que solo devuelve la
   * imagen si pertenece al artículo indicado.
   *
   * @param itemId identificador del artículo académico
   * @param imageId identificador de la imagen
   * @return la imagen encontrada
   */
  @Override
  public AcademicItemImage selectById(Integer itemId, Integer imageId) {
    return academicItemImageStorage.findById(itemId, imageId);
  }
}
