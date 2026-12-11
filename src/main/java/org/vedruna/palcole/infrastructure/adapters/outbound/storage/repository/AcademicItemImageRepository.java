package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;

/** Repositorio JPA para la gestión de entidades {@link AcademicItemImageEntity}. */
@Repository
public interface AcademicItemImageRepository
    extends JpaRepository<AcademicItemImageEntity, Integer> {

  /**
   * Obtiene todas las imágenes de un artículo académico ordenadas por su posición.
   *
   * @param itemId identificador del artículo académico.
   * @return lista ordenada de imágenes del artículo.
   */
  List<AcademicItemImageEntity> findAllByAcademicItemItemIdOrderByPosition(Integer itemId);

  /**
   * Busca una imagen concreta perteneciente a un artículo académico específico.
   *
   * @param imageId identificador de la imagen.
   * @param itemId identificador del artículo académico.
   * @return imagen encontrada, si existe.
   */
  Optional<AcademicItemImageEntity> findByImageIdAndAcademicItemItemId(
      Integer imageId, Integer itemId);

  /**
   * Cuenta el número de imágenes asociadas a un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @return cantidad total de imágenes del artículo.
   */
  long countByAcademicItemItemId(Integer itemId);

  /**
   * Obtiene la imagen con la posición más alta de un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @return imagen con la última posición, si existe.
   */
  Optional<AcademicItemImageEntity> findTopByAcademicItem_ItemIdOrderByPositionDesc(Integer itemId);
}
