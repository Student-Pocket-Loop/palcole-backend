package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.PromotionEntity;

/** Repositorio JPA para la gestión de entidades {@link PromotionEntity}. */
@Repository
public interface PromotionRepository
    extends JpaRepository<PromotionEntity, Integer>, JpaSpecificationExecutor<PromotionEntity> {}
