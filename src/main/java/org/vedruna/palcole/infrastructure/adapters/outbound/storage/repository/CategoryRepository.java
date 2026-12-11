package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;

/** Repositorio JPA para la gestión de entidades {@link CategoryEntity}. */
@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Integer> {}
