package org.vedruna.palcole.application.messages;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.MessageNotFoundException;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Tests unitarios de {@link SelectMessageByIdUseCaseImpl}.
 *
 * <p>Cubren la consulta de un mensaje por identificador en la capa de aplicación, usando un mock
 * del puerto de salida {@link MessageStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectMessageByIdUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de mensajes. */
  @Mock private MessageStorage messageStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectMessageByIdUseCaseImpl selectMessageByIdUseCaseImpl;

  /**
   * Crea un mensaje de prueba con los valores indicados.
   *
   * @param messageId identificador del mensaje
   * @param content contenido del mensaje
   * @return mensaje de la conversación 1, remitente 2 y fecha 01/09/2026 10:00
   */
  private Message crearMessage(Integer messageId, String content) {
    Message o = new Message();
    o.setMessageId(messageId);
    o.setConversationId(1);
    o.setSenderId(2);
    o.setContent(content);
    o.setSentAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Verifica que se devuelve el mensaje existente cuando el id es válido.
   *
   * <p>Entrada: id 1. El mock devuelve el mensaje "Hola"; se comprueba que el resultado no es nulo
   * y coincide con el almacenado.
   */
  @Test
  @DisplayName("Test caso de uso selectMessageById Ok")
  void selectMessageByIdOkTest() {

    // INPUT
    Integer messageIdInput = 1;

    // ESPERADO
    Message messageEsperado = crearMessage(1, "Hola");

    // MOCKS
    when(messageStorage.findMessageById(messageIdInput)).thenReturn(messageEsperado);

    // EJECUCIÓN
    Message res = selectMessageByIdUseCaseImpl.selectMessageById(messageIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(messageEsperado, res);
        });
    verify(messageStorage).findMessageById(messageIdInput);
  }

  /**
   * Verifica el caso de error cuando el mensaje no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link MessageNotFoundException} y se comprueba que el mensaje
   * es "No se encuentra el mensaje con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso selectMessageById Ko")
  void selectMessageByIdKoTest() {

    // INPUT
    Integer messageIdInput = 99;

    // MOCKS
    when(messageStorage.findMessageById(messageIdInput))
        .thenThrow(new MessageNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    MessageNotFoundException ex =
        assertThrows(
            MessageNotFoundException.class,
            () -> selectMessageByIdUseCaseImpl.selectMessageById(messageIdInput));

    assertEquals("No se encuentra el mensaje con id: 99", ex.getMessage());
  }
}
