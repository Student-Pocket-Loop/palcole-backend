package org.vedruna.palcole.application.conversations;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Tests unitarios de {@link DeleteConversationUseCaseImpl}.
 *
 * <p>Cubren el borrado de conversaciones en la capa de aplicación, usando un mock del puerto de
 * salida {@link ConversationStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteConversationUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de conversaciones. */
  @Mock private ConversationStorage conversationStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteConversationUseCaseImpl deleteConversationUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el id existe.
   *
   * <p>Entrada: id 1. El mock no lanza error y se comprueba que se invoca una única vez.
   */
  @Test
  @DisplayName("Test caso de uso deleteConversation Ok")
  void deleteConversationOkTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // MOCKS
    doNothing().when(conversationStorage).deleteConversation(conversationIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(() -> deleteConversationUseCaseImpl.deleteConversation(conversationIdInput));
    verify(conversationStorage).deleteConversation(conversationIdInput);
  }

  /**
   * Verifica el caso de error cuando la conversación a borrar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link ConversationNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra la conversación con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso deleteConversation Ko")
  void deleteConversationKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    doThrow(new ConversationNotFoundException(99))
        .when(conversationStorage)
        .deleteConversation(conversationIdInput);

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> deleteConversationUseCaseImpl.deleteConversation(conversationIdInput));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
  }
}
