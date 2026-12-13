package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Repositorio JPA para la gestión de entidades {@link ConversationEntity}. */
@Repository
public interface ConversationRepository extends JpaRepository<ConversationEntity, Integer> {

  /**
   * Busca la conversación de un comprador sobre un artículo concreto.
   *
   * <p>Se usa para que iniciar un chat sea idempotente y no se dupliquen conversaciones cuando el
   * usuario pulsa varias veces el botón de contacto.
   *
   * @param item artículo sobre el que se habla
   * @param buyer comprador que abre la conversación
   * @return la conversación existente, si la hay
   */
  Optional<ConversationEntity> findByItemAndBuyer(AcademicItemEntity item, UserEntity buyer);

  /**
   * Devuelve las conversaciones en las que un usuario actúa como comprador.
   *
   * @param buyer usuario comprador
   * @return conversaciones abiertas por ese comprador
   */
  List<ConversationEntity> findByBuyer(UserEntity buyer);

  /**
   * Devuelve las conversaciones abiertas sobre artículos de un vendedor.
   *
   * @param student usuario propietario de los artículos
   * @return conversaciones sobre sus artículos
   */
  List<ConversationEntity> findByItemStudent(UserEntity student);
}
