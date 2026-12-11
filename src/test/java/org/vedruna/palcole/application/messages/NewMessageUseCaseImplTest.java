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
import org.springframework.dao.DataIntegrityViolationException;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Tests unitarios de {@link NewMessageUseCaseImpl}.
 *
 * <p>Cubren la creación de mensajes en la capa de aplicación, usando un mock del puerto de salida
 * {@link MessageStorage}.
 */
@ExtendWith(MockitoExtension.class)
class NewMessageUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de mensajes. */
  @Mock private MessageStorage messageStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private NewMessageUseCaseImpl newMessageUseCaseImpl;

  /**
   * Crea un mensaje de prueba con los valores indicados.
   *
   * @param messageId identificador del mensaje (nulo si aún no está persistido)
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
   * Verifica que el mensaje se crea correctamente.
   *
   * <p>Entrada: mensaje sin id "Hola". El mock devuelve el mensaje persistido con id 3; se
   * comprueba que el resultado coincide y que se asigna fecha de envío a la entrada.
   */
  @Test
  @DisplayName("Test caso de uso newMessage Ok")
  void newMessageOkTest() {

    // INPUT
    Message newMessageInput = crearMessage(null, "Hola");

    // ESPERADO
    Message messageEsperado = crearMessage(3, "Hola");

    // MOCKS
    Message messageCreadoMock = crearMessage(3, "Hola");

    when(messageStorage.insertMessage(newMessageInput)).thenReturn(messageCreadoMock);

    // EJECUCIÓN
    Message res = newMessageUseCaseImpl.newMessage(newMessageInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(messageEsperado, res);
          assertNotNull(newMessageInput.getSentAt());
        });
    verify(messageStorage).insertMessage(newMessageInput);
  }

  /**
   * Verifica el caso de error por conflicto de integridad al insertar.
   *
   * <p>Entrada: mensaje sin id "Hola". El mock lanza {@link DataIntegrityViolationException} con el
   * mensaje "Conflicto con los datos existentes", que se propaga y se verifica como no nulo.
   */
  @Test
  @DisplayName("Test caso de uso newMessage Ko")
  void newMessageKoTest() {

    // INPUT
    Message newMessageInput = crearMessage(null, "Hola");

    // MOCKS
    when(messageStorage.insertMessage(newMessageInput))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> newMessageUseCaseImpl.newMessage(newMessageInput));

    assertNotNull(ex.getMessage());
    verify(messageStorage).insertMessage(newMessageInput);
  }
}
