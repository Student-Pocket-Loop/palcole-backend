package org.vedruna.palcole.application.conversations;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/** Prueba unitaria del caso de uso de edición de conversaciones. */
@ExtendWith(MockitoExtension.class)
class UpdateConversationUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private ConversationStorage storage;

  /** Caso de uso bajo prueba. */
  @InjectMocks private UpdateConversationUseCaseImpl useCase;

  /** Comprueba que el caso de uso devuelve el resultado del puerto de persistencia. */
  @Test
  void returnsTheUpdatedRecordFromStorage() {
    Conversation expected = new Conversation();
    when(storage.updateConversation(2, 3, 4)).thenReturn(expected);

    assertSame(expected, useCase.updateConversation(2, 3, 4));
  }
}
