package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemId;

/** Repositorio JPA para la gestión de entidades {@link FavoriteItemEntity}. */
/** Repositorio JPA de artículos favoritos identificados por usuario y artículo. */
public interface FavoriteItemRepository extends JpaRepository<FavoriteItemEntity, FavoriteItemId> {

  /**
   * Sustituye el artículo de la clave compuesta del favorito.
   *
   * @param userId identificador del propietario del favorito
   * @param itemId identificador actual
   * @param newItemId identificador del destino
   * @return número de filas actualizadas
   */
  @Modifying
  @Query(
      value =
          "UPDATE favorite_items SET item_id = :newItemId WHERE user_id = :userId AND item_id = :itemId",
      nativeQuery = true)
  int replaceTarget(
      @Param("userId") Integer userId,
      @Param("itemId") Integer itemId,
      @Param("newItemId") Integer newItemId);
}
