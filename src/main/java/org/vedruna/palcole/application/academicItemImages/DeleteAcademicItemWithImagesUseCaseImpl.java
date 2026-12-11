package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/**
 * Implementación del caso de uso {@link DeleteAcademicItemWithImagesUseCase}.
 *
 * <p>Servicio de aplicación que elimina un artículo académico junto con sus imágenes. Combina los
 * casos de uso {@link SelectAllAcademicItemImagesUseCase} y {@link DeleteAcademicItemUseCase} con
 * el puerto de salida {@link AcademicItemImageStorage}.
 *
 * <p>Orden de la operación: primero se recuperan las imágenes (para conocer sus identificadores
 * remotos), después se borra el artículo con sus registros de imagen y, por último, se eliminan los
 * ficheros alojados en Cloudinary.
 */
public class DeleteAcademicItemWithImagesUseCaseImpl
    implements DeleteAcademicItemWithImagesUseCase {

  /** Caso de uso que obtiene las imágenes del artículo antes de borrarlo. */
  private final SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase;

  /** Caso de uso que elimina el artículo y sus registros asociados. */
  private final DeleteAcademicItemUseCase deleteAcademicItemUseCase;

  /** Puerto de salida utilizado para borrar los ficheros remotos de las imágenes. */
  private final AcademicItemImageStorage academicItemImageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param selectAllAcademicItemImagesUseCase caso de uso de consulta de imágenes por artículo
   * @param deleteAcademicItemUseCase caso de uso de borrado de artículos académicos
   * @param academicItemImageStorage puerto de salida de imágenes de artículos académicos
   */
  public DeleteAcademicItemWithImagesUseCaseImpl(
      SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase,
      DeleteAcademicItemUseCase deleteAcademicItemUseCase,
      AcademicItemImageStorage academicItemImageStorage) {
    this.selectAllAcademicItemImagesUseCase = selectAllAcademicItemImagesUseCase;
    this.deleteAcademicItemUseCase = deleteAcademicItemUseCase;
    this.academicItemImageStorage = academicItemImageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Recupera las imágenes del artículo, borra el artículo y, a continuación, elimina los
   * ficheros remotos. Si el artículo no existe, el fallo lo determina el caso de uso de borrado.
   *
   * @param itemId identificador del artículo académico a eliminar
   */
  @Override
  public void deleteAcademicItem(Integer itemId) {
    List<AcademicItemImage> images = selectAllAcademicItemImagesUseCase.selectAllByItemId(itemId);
    deleteAcademicItemUseCase.deleteAcademicItem(itemId);
    academicItemImageStorage.deleteCloudinaryImages(images);
  }
}
