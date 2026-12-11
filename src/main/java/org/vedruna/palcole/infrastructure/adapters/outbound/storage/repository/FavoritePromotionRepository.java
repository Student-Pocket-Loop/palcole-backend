package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.FavoritePromotionId;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoritePromotionEntity;

/** Repositorio JPA para la gestión de entidades {@link FavoritePromotionEntity}. */
@Repository
public interface FavoritePromotionRepository
    extends JpaRepository<FavoritePromotionEntity, FavoritePromotionId> {}
