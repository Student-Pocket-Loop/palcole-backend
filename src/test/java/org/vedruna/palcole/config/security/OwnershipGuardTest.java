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

@ExtendWith(MockitoExtension.class)
class OwnershipGuardTest {

  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private ConversationRepository conversationRepository;

  @Mock private MarketplaceTransactionRepository marketplaceTransactionRepository;

  @Mock private MessageRepository messageRepository;

  @InjectMocks private OwnershipGuard ownershipGuard;

  @Test
  void missingAcademicItemIsNotOwned() {
    when(academicItemRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isAcademicItemOwner(1, 2));
  }

  @Test
  void missingConversationHasNoParticipants() {
    when(conversationRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isConversationParticipant(1, 2));
  }

  @Test
  void missingMessageHasNoSender() {
    when(messageRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isMessageSender(1, 2));
  }

  @Test
  void missingMessageHasNoParticipants() {
    when(messageRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isMessageParticipant(1, 2));
  }

  @Test
  void missingMarketplaceTransactionHasNoParticipants() {
    when(marketplaceTransactionRepository.findById(1)).thenReturn(Optional.empty());

    assertFalse(ownershipGuard.isMarketplaceTransactionParticipant(1, 2));
  }

  @Test
  void buyerIsMarketplaceTransactionParticipant() {
    UserEntity buyer = new UserEntity();
    buyer.setUserId(2);
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setBuyer(buyer);
    when(marketplaceTransactionRepository.findById(1)).thenReturn(Optional.of(transaction));

    assertTrue(ownershipGuard.isMarketplaceTransactionParticipant(1, 2));
  }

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
