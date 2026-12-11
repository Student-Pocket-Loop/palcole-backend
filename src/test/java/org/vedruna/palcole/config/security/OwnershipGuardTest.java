package org.vedruna.palcole.config.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ConversationRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MessageRepository;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Tests unitarios de {@link OwnershipGuard}, el guardián de propiedad de recursos.
 *
 * <p>Verifica que las comprobaciones de pertenencia (ítems académicos, conversaciones, mensajes y
 * transacciones del marketplace) fallan de forma segura cuando el recurso no existe y distinguen
 * correctamente entre un usuario implicado y uno ajeno. Usa {@link MockitoExtension} para simular
 * los repositorios y {@link InjectMocks} para construir el guardián con ellos.
 */
@ExtendWith(MockitoExtension.class)
class OwnershipGuardTest {

  /** Repositorio simulado de ítems académicos. */
  @Mock private AcademicItemRepository academicItemRepository;

  /** Repositorio simulado de conversaciones. */
  @Mock private ConversationRepository conversationRepository;

  /** Repositorio simulado de transacciones del marketplace. */
  @Mock private MarketplaceTransactionRepository marketplaceTransactionRepository;

  /** Repositorio simulado de mensajes. */
  @Mock private MessageRepository messageRepository;

  /** Guardián bajo prueba, con los repositorios anteriores inyectados. */
  @InjectMocks private OwnershipGuard ownershipGuard;

  /**
   * Comprueba que un ítem académico inexistente no se considera propiedad de nadie.
   *
   * <p>Entrada: {@code findById(1)} devuelve {@link Optional#empty()}. Resultado esperado: la
   * comprobación de propiedad para el usuario {@code 2} devuelve {@code false}.
   */
  @Test
  void missingAcademicItemIsNotOwned() {
    when(academicItemRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isAcademicItemOwner(1, 2));
  }

  /**
   * Comprueba que una conversación inexistente no tiene participantes.
   *
   * <p>Entrada: {@code findById(1)} devuelve vacío. Resultado esperado: {@code false} para el
   * usuario {@code 2}.
   */
  @Test
  void missingConversationHasNoParticipants() {
    when(conversationRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isConversationParticipant(1, 2));
  }

  /**
   * Comprueba que un mensaje inexistente no tiene remitente.
   *
   * <p>Entrada: {@code findById(1)} devuelve vacío. Resultado esperado: {@code false} para el
   * usuario {@code 2}.
   */
  @Test
  void missingMessageHasNoSender() {
    when(messageRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isMessageSender(1, 2));
  }

  /**
   * Comprueba que un mensaje inexistente no tiene participantes.
   *
   * <p>Entrada: {@code findById(1)} devuelve vacío. Resultado esperado: {@code false} para el
   * usuario {@code 2}.
   */
  @Test
  void missingMessageHasNoParticipants() {
    when(messageRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isMessageParticipant(1, 2));
  }

  /**
   * Comprueba que una transacción del marketplace inexistente no tiene participantes.
   *
   * <p>Entrada: {@code findById(1)} devuelve vacío. Resultado esperado: {@code false} para el
   * usuario {@code 2}.
   */
  @Test
  void missingMarketplaceTransactionHasNoParticipants() {
    when(marketplaceTransactionRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isMarketplaceTransactionParticipant(1, 2));
  }

  /**
   * Comprueba que el comprador de una transacción es considerado participante.
   *
   * <p>Entrada: transacción cuyo comprador es el usuario {@code 2}. Resultado esperado: la
   * comprobación de participación para el usuario {@code 2} devuelve {@code true}.
   */
  @Test
  void buyerIsMarketplaceTransactionParticipant() {
    UserEntity buyer = new UserEntity();
    buyer.setUserId(2);
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setBuyer(buyer);
    when(marketplaceTransactionRepository.findById(1)).thenReturn(Optional.of(transaction));

    assertTrue(ownershipGuard.isMarketplaceTransactionParticipant(1, 2));
  }

  /**
   * Comprueba que un usuario ajeno a la transacción no es participante.
   *
   * <p>Entrada: transacción con comprador {@code 3} y vendedor {@code 4}. Resultado esperado: el
   * usuario {@code 2} no participa, por lo que se devuelve {@code false}.
   */
  @Test
  void unrelatedUserIsNotMarketplaceTransactionParticipant() {
    UserEntity buyer = new UserEntity();
    buyer.setUserId(3);
    UserEntity seller = new UserEntity();
    seller.setUserId(4);
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setBuyer(buyer);
    transaction.setSeller(seller);
    when(marketplaceTransactionRepository.findById(1)).thenReturn(Optional.of(transaction));

    assertFalse(ownershipGuard.isMarketplaceTransactionParticipant(1, 2));
  }
}
