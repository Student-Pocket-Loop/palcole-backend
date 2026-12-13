package org.vedruna.palcole.infrastructure;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.conversations.ConversationConflictException;
import org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ConversationOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ConversationSummaryOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ConversationRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MessageRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Adaptador de salida de las conversaciones. Implementa el puerto {@link ConversationStorage} sobre
 * el repositorio JPA {@link ConversationRepository}, el repositorio de artículos académicos y el
 * repositorio de usuarios.
 *
 * <p>Al crear una conversación resuelve el artículo y el comprador a partir de sus identificadores,
 * de forma que la entidad queda correctamente enlazada antes de persistirse.
 */
@Component
@AllArgsConstructor
@Slf4j
public class ConversationStorageImpl implements ConversationStorage {

  /** Repositorio JPA de conversaciones. */
  private final ConversationRepository conversationRepository;

  /** Conversor entre entidades de conversación y modelos de dominio. */
  private final ConversationOutConverter conversationOutConverter;

  /** Repositorio JPA de usuarios, usado para resolver el comprador. */
  private final UserRepository userRepository;

  /** Repositorio JPA de artículos académicos. */
  private final AcademicItemRepository academicItemRepository;

  /** Repositorio JPA de mensajes, usado para resolver el último mensaje de cada chat. */
  private final MessageRepository messageRepository;

  /** Conversor entre entidades de conversación y resúmenes de la bandeja de entrada. */
  private final ConversationSummaryOutConverter summaryConverter;

  /**
   * Recupera todas las conversaciones de forma paginada.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de conversaciones de dominio con sus metadatos de paginación
   */
  @Override
  public PageModel<Conversation> selectAllConversations(PageableModel pageableModel) {
    Pageable pageable = conversationOutConverter.toPageable(pageableModel);
    Page<ConversationEntity> conversationPage = conversationRepository.findAll(pageable);
    return conversationOutConverter.toConversationPageModel(conversationPage);
  }

  /**
   * Busca una conversación por su identificador.
   *
   * @param conversationId identificador de la conversación
   * @return la conversación de dominio encontrada
   * @throws ConversationNotFoundException si no existe ninguna conversación con ese identificador
   */
  @Override
  public Conversation findConversationById(Integer conversationId) {
    ConversationEntity conversationEntity =
        conversationRepository
            .findById(conversationId)
            .orElseThrow(() -> new ConversationNotFoundException(conversationId));
    return conversationOutConverter.toDomain(conversationEntity);
  }

  /**
   * Busca la conversación de un comprador sobre un artículo concreto.
   *
   * <p>Bloquea el artículo durante la transacción de apertura para evitar que coincida con una
   * edición de otra conversación del mismo artículo.
   *
   * @param itemId identificador del artículo
   * @param buyerId identificador del comprador
   * @return la conversación existente, o vacío si todavía no se ha abierto
   */
  @Override
  public Optional<Conversation> findConversationByItemAndBuyer(Integer itemId, Integer buyerId) {
    AcademicItemEntity item =
        academicItemRepository
            .findAcademicItemForUpdateByItemId(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));

    UserEntity buyer =
        userRepository.findById(buyerId).orElseThrow(() -> new UserNotFoundException(buyerId));

    Optional<ConversationEntity> existing = conversationRepository.findByItemAndBuyer(item, buyer);

    if (existing.isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(conversationOutConverter.toDomain(existing.get()));
  }

  /**
   * Recupera el resumen de las conversaciones de un usuario, ordenadas por actividad reciente.
   *
   * @param userId identificador del usuario autenticado
   * @return resúmenes de conversación con interlocutor, artículo y último mensaje
   */
  @Override
  public List<ConversationSummary> selectConversationsByUser(Integer userId) {
    UserEntity user =
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

    Map<Integer, ConversationEntity> chats = new LinkedHashMap<>();

    for (ConversationEntity chat : conversationRepository.findByBuyer(user)) {
      chats.put(chat.getConversationId(), chat);
    }

    for (ConversationEntity chat : conversationRepository.findByItemStudent(user)) {
      chats.putIfAbsent(chat.getConversationId(), chat);
    }

    List<ConversationSummary> summaries = new ArrayList<>();

    for (ConversationEntity chat : chats.values()) {
      MessageEntity lastMessage =
          messageRepository
              .findTopByConversation_ConversationIdOrderByMessageIdDesc(chat.getConversationId())
              .orElse(null);

      summaries.add(summaryConverter.toSummary(chat, lastMessage, userId));
    }

    summaries.sort(
        Comparator.comparing(
            ConversationSummary::getActivityAt, Comparator.nullsLast(Comparator.reverseOrder())));

    return summaries;
  }

  /**
   * Crea una conversación nueva resolviendo el artículo y el comprador.
   *
   * @param newConversation datos de dominio de la conversación a crear
   * @return la conversación persistida convertida a dominio
   * @throws AcademicItemNotFoundException si el artículo indicado no existe
   * @throws UserNotFoundException si el comprador no existe
   */
  @Override
  public Conversation insertConversation(Conversation newConversation) {
    ConversationEntity conversationEntity = conversationOutConverter.toEntity(newConversation);

    Integer itemId = newConversation.getItemId();
    AcademicItemEntity academicItemEntity =
        academicItemRepository
            .findById(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));

    Integer buyerId = newConversation.getBuyerId();
    UserEntity buyerEntity =
        userRepository.findById(buyerId).orElseThrow(() -> new UserNotFoundException(buyerId));

    conversationEntity.setItem(academicItemEntity);
    conversationEntity.setBuyer(buyerEntity);

    return conversationOutConverter.toDomain(conversationRepository.save(conversationEntity));
  }

  /**
   * Actualiza el artículo y comprador de una conversación sin mensajes.
   *
   * <p>Bloquea el artículo y la conversación para coordinar la edición con el alta de chats y el
   * envío de mensajes.
   *
   * @param conversationId identificador de la conversación
   * @param itemId identificador del nuevo artículo
   * @param buyerId identificador del nuevo comprador
   * @return la conversación actualizada
   * @throws ConversationConflictException si hay mensajes o si ya existe un chat para la pareja
   *     indicada
   */
  @Override
  @Transactional
  public Conversation updateConversation(Integer conversationId, Integer itemId, Integer buyerId) {
    AcademicItemEntity item =
        academicItemRepository
            .findAcademicItemForUpdateByItemId(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
    ConversationEntity conversation =
        conversationRepository
            .findForUpdateByConversationId(conversationId)
            .orElseThrow(() -> new ConversationNotFoundException(conversationId));
    if (messageRepository.existsByConversation_ConversationId(conversationId)) {
      throw new ConversationConflictException("La conversación ya contiene mensajes.");
    }

    UserEntity buyer =
        userRepository.findById(buyerId).orElseThrow(() -> new UserNotFoundException(buyerId));
    if (conversationRepository.existsByItemAndBuyerAndConversationIdNot(
        item, buyer, conversationId)) {
      throw new ConversationConflictException(
          "Ya existe una conversación para ese artículo y comprador.");
    }

    conversation.setItem(item);
    conversation.setBuyer(buyer);
    log.debug("Conversación {} editada para el artículo {}", conversationId, itemId);
    return conversationOutConverter.toDomain(conversationRepository.save(conversation));
  }

  /**
   * Elimina una conversación existente. Los mensajes asociados se borran en cascada por la base de
   * datos.
   *
   * @param conversationId identificador de la conversación a eliminar
   * @throws ConversationNotFoundException si no existe ninguna conversación con ese identificador
   */
  @Override
  public void deleteConversation(Integer conversationId) {
    if (!conversationRepository.existsById(conversationId)) {
      throw new ConversationNotFoundException(conversationId);
    }
    conversationRepository.deleteById(conversationId);
  }
}
