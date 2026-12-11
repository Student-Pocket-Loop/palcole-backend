package org.vedruna.palcole.domain.ports.inbound.academicItems;

/**
 * Puerto de entrada para eliminar un artículo académico del catálogo.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira el registro del
 * artículo. La eliminación de sus imágenes y de los ficheros asociados se delega en el caso de uso
 * específico de borrado con imágenes.
 */
public interface DeleteAcademicItemUseCase {
  /**
   * Elimina el artículo académico identificado por {@code itemId}.
   *
   * @param itemId identificador del artículo que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   */
  void deleteAcademicItem(Integer itemId);
}
