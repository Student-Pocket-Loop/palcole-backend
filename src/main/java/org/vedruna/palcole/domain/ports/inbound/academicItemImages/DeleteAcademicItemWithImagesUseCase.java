package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

/**
 * Puerto de entrada para eliminar un artículo académico junto con todas sus imágenes.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que garantiza la eliminación
 * coordinada del artículo y de sus recursos de imagen, evitando dejar ficheros huérfanos en el
 * almacenamiento externo.
 */
public interface DeleteAcademicItemWithImagesUseCase {
  /**
   * Elimina el artículo {@code itemId} y todas las imágenes que tenga asociadas.
   *
   * @param itemId identificador del artículo que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   */
  void deleteAcademicItem(Integer itemId);
}
