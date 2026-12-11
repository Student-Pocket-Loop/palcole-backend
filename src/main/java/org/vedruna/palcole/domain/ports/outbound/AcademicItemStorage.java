package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de artículos académicos. */
public interface AcademicItemStorage {

  /**
   * Obtiene una página de artículos académicos aplicando criterios de búsqueda.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @param searchCriteria criterios opcionales de filtrado.
   * @return página de artículos académicos.
   */
  PageModel<AcademicItem> selectAllAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria);

  /**
   * Obtiene una página de artículos académicos disponibles, excluyendo opcionalmente los de un
   * estudiante.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @param searchCriteria criterios opcionales de filtrado.
   * @param excludedStudentId identificador del estudiante cuyos artículos se excluyen, o {@code
   *     null}.
   * @return página de artículos académicos disponibles.
   */
  PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId);

  /**
   * Busca un artículo académico por su identificador.
   *
   * @param itemId identificador del artículo.
   * @return el artículo académico encontrado.
   */
  AcademicItem findAcademicItemById(Integer itemId);

  /**
   * Actualiza los datos de un artículo académico existente.
   *
   * @param itemId identificador del artículo a actualizar.
   * @param newAcademicItem nuevos datos del artículo.
   * @return el artículo académico actualizado.
   */
  AcademicItem updateAcademicItem(Integer itemId, AcademicItem newAcademicItem);

  /**
   * Registra un nuevo artículo académico.
   *
   * @param newAcademicItem datos del artículo a crear.
   * @return el artículo académico creado.
   */
  AcademicItem insertAcademicItem(AcademicItem newAcademicItem);

  /**
   * Elimina un artículo académico por su identificador.
   *
   * @param itemId identificador del artículo a eliminar.
   */
  void deleteAcademicItem(Integer itemId);
}
