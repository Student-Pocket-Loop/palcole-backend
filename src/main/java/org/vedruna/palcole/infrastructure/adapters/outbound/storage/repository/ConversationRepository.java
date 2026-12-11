package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;

/** Repositorio JPA para la gestión de entidades {@link ConversationEntity}. */
@Repository
public interface ConversationRepository extends JpaRepository<ConversationEntity, Integer> {}
