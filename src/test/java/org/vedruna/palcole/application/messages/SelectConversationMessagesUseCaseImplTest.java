package org.vedruna.palcole.application.messages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Tests unitarios de {@link SelectConversationMessagesUseCaseImpl}.
 *
 * <p>Cubren la consulta del historial de un chat en la capa de aplicación, simulando el puerto de
 * salida {@link MessageStorage} con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class SelectConversationMessagesUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de mensajes. */
  @Mock private MessageStorage messageStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectConversationMessagesUseCaseImpl selectConversationMessagesUseCaseImpl;

  /**
   * Crea un mensaje de prueba.
   *
   * @param messageId identificador del mensaje
   * @param content contenido del mensaje
   * @return mensaje con conversación 1 y remitente 2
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

  /** Verifica que se devuelven solo los mensajes posteriores al identificador indicado. */
  @Test
  @DisplayName("Test caso de uso selectMessages Ok (solo nuevos)")
  void selectMessagesOkTest() {

    // INPUT
    Integer conversationIdInput = 1;
    Integer afterMessageIdInput = 5;

    // ESPERADO
    List<Message> mensajesEsperados =
        List.of(crearMessage(6, "Hola"), crearMessage(7, "¿Sigue disponible?"));

    // MOCKS
    when(messageStorage.selectMessagesByConversation(conversationIdInput, afterMessageIdInput))
        .thenReturn(mensajesEsperados);

    // EJECUCIÓN
    List<Message> res =
        selectConversationMessagesUseCaseImpl.selectMessages(
            conversationIdInput, afterMessageIdInput);

    // VALIDACIONES
    assertEquals(mensajesEsperados, res);
    verify(messageStorage).selectMessagesByConversation(conversationIdInput, afterMessageIdInput);
  }

  /** Verifica que se devuelve todo el historial cuando no se indica {@code afterMessageId}. */
  @Test
  @DisplayName("Test caso de uso selectMessages Ok (historial completo)")
  void selectMessagesWithoutAfterTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // ESPERADO
    List<Message> mensajesEsperados = List.of(crearMessage(1, "Hola"));

    // MOCKS
    when(messageStorage.selectMessagesByConversation(conversationIdInput, null))
        .thenReturn(mensajesEsperados);

    // EJECUCIÓN
    List<Message> res =
        selectConversationMessagesUseCaseImpl.selectMessages(conversationIdInput, null);

    // VALIDACIONES
    assertEquals(mensajesEsperados, res);
  }

  /** Verifica que una conversación sin mensajes devuelve una lista vacía. */
  @Test
  @DisplayName("Test caso de uso selectMessages vacío")
  void selectMessagesEmptyTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // MOCKS
    when(messageStorage.selectMessagesByConversation(conversationIdInput, null))
        .thenReturn(List.of());

    // EJECUCIÓN
    List<Message> res =
        selectConversationMessagesUseCaseImpl.selectMessages(conversationIdInput, null);

    // VALIDACIONES
    assertTrue(res.isEmpty());
  }
}
