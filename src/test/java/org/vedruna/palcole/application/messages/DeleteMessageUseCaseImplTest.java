package org.vedruna.palcole.application.messages;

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
import org.vedruna.palcole.domain.exception.MessageNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Tests unitarios de {@link DeleteMessageUseCaseImpl}.
 *
 * <p>Cubren el borrado de mensajes en la capa de aplicación, usando un mock del puerto de salida
 * {@link MessageStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteMessageUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de mensajes. */
  @Mock private MessageStorage messageStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteMessageUseCaseImpl deleteMessageUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el id existe.
   *
   * <p>Entrada: id 1. El mock no lanza error y se comprueba que se invoca una única vez.
   */
  @Test
  @DisplayName("Test caso de uso deleteMessage Ok")
  void deleteMessageOkTest() {

    // INPUT
    Integer messageIdInput = 1;

    // MOCKS
    doNothing().when(messageStorage).deleteMessage(messageIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(() -> deleteMessageUseCaseImpl.deleteMessage(messageIdInput));
    verify(messageStorage).deleteMessage(messageIdInput);
  }

  /**
   * Verifica el caso de error cuando el mensaje a borrar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link MessageNotFoundException} y se comprueba que el mensaje
   * es "No se encuentra el mensaje con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso deleteMessage Ko")
  void deleteMessageKoTest() {

    // INPUT
    Integer messageIdInput = 99;

    // MOCKS
    doThrow(new MessageNotFoundException(99)).when(messageStorage).deleteMessage(messageIdInput);

    // EJECUCIÓN Y VALIDACIONES
    MessageNotFoundException ex =
        assertThrows(
            MessageNotFoundException.class,
            () -> deleteMessageUseCaseImpl.deleteMessage(messageIdInput));

    assertEquals("No se encuentra el mensaje con id: 99", ex.getMessage());
  }
}
