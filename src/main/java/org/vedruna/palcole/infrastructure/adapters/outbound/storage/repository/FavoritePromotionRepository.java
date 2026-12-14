package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.FavoritePromotionId;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoritePromotionEntity;

/** Repositorio JPA para la gestión de entidades {@link FavoritePromotionEntity}. */
@Repository
public interface FavoritePromotionRepository
    extends JpaRepository<FavoritePromotionEntity, FavoritePromotionId> {

  /**
   * Sustituye la promoción de la clave compuesta del favorito.
   *
   * @param userId identificador del propietario del favorito
   * @param promotionId identificador actual
   * @param newPromotionId identificador del destino
   * @return número de filas actualizadas
   */
  @Modifying
  @Query(
      value =
          "UPDATE favorite_promotions SET promotion_id = :newPromotionId WHERE user_id = :userId AND promotion_id = :promotionId",
      nativeQuery = true)
  int replaceTarget(
      @Param("userId") Integer userId,
      @Param("promotionId") Integer promotionId,
      @Param("newPromotionId") Integer newPromotionId);
}
