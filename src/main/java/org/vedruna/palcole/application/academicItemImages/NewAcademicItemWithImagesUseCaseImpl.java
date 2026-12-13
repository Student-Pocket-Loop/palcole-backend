package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.exception.academicItemImages.InvalidAcademicItemImageException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.NewAcademicItemUseCase;

/**
 * Implementación del caso de uso {@link NewAcademicItemWithImagesUseCase}.
 *
 * <p>Servicio de aplicación que compone la creación de un artículo académico y la subida de sus
 * imágenes en una única operación de negocio. Para ello reutiliza los casos de uso de entrada
 * {@link NewAcademicItemUseCase}, {@link NewAcademicItemImageUseCase} y {@link
 * DeleteAcademicItemUseCase}, actuando como orquestador dentro de la capa de aplicación.
 *
 * <p>Reglas de negocio aplicadas:
 *
 * <ul>
 *   <li>Un artículo admite como máximo cinco imágenes.
 *   <li>Si la subida de imágenes falla después de crear el artículo, se compensa eliminando el
 *       artículo recién creado para no dejar registros huérfanos.
 * </ul>
 */
public class NewAcademicItemWithImagesUseCaseImpl implements NewAcademicItemWithImagesUseCase {

  /** Caso de uso encargado de persistir el artículo académico. */
  private final NewAcademicItemUseCase newAcademicItemUseCase;

  /** Caso de uso encargado de subir y persistir las imágenes del artículo. */
  private final NewAcademicItemImageUseCase newAcademicItemImageUseCase;

  /** Caso de uso utilizado para compensar la creación si falla la subida de imágenes. */
  private final DeleteAcademicItemUseCase deleteAcademicItemUseCase;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param newAcademicItemUseCase caso de uso de creación de artículos académicos
   * @param newAcademicItemImageUseCase caso de uso de creación de imágenes de artículos
   * @param deleteAcademicItemUseCase caso de uso de borrado de artículos, usado como compensación
   */
  public NewAcademicItemWithImagesUseCaseImpl(
      NewAcademicItemUseCase newAcademicItemUseCase,
      NewAcademicItemImageUseCase newAcademicItemImageUseCase,
      DeleteAcademicItemUseCase deleteAcademicItemUseCase) {
    this.newAcademicItemUseCase = newAcademicItemUseCase;
    this.newAcademicItemImageUseCase = newAcademicItemImageUseCase;
    this.deleteAcademicItemUseCase = deleteAcademicItemUseCase;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Crea primero el artículo y, si se han recibido imágenes, las sube asociadas a su
   * identificador. Devuelve el artículo con la lista de imágenes ya asignada.
   *
   * @param academicItem datos del artículo académico a crear
   * @param imageUploads imágenes a subir; puede ser {@code null} o estar vacía
   * @return el artículo creado, con sus imágenes si se subieron correctamente
   * @throws IllegalArgumentException si se envían más de cinco imágenes
   * @throws RuntimeException si falla la creación de las imágenes; en ese caso se intenta borrar el
   *     artículo creado y, si la compensación también falla, su excepción se añade como suprimida
   */
  @Override
  public AcademicItem newAcademicItem(
      AcademicItem academicItem, List<AcademicItemImageUpload> imageUploads) {
    if (imageUploads != null && imageUploads.size() > 5) {
      throw new InvalidAcademicItemImageException("Un artículo puede tener como máximo 5 imágenes");
    }

    AcademicItem createdItem = newAcademicItemUseCase.newAcademicItem(academicItem);
    if (imageUploads == null || imageUploads.isEmpty()) {
      return createdItem;
    }

    try {
      List<AcademicItemImage> images =
          newAcademicItemImageUseCase.newImages(createdItem.getItemId(), imageUploads);
      createdItem.setImages(images);
      return createdItem;
    } catch (RuntimeException exception) {
      try {
        deleteAcademicItemUseCase.deleteAcademicItem(createdItem.getItemId());
      } catch (RuntimeException cleanupException) {
        exception.addSuppressed(cleanupException);
      }
      throw exception;
    }
  }
}
