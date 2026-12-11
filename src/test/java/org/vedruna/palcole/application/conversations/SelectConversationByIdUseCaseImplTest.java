package org.vedruna.palcole.application.conversations;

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
import org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Tests unitarios de {@link SelectConversationByIdUseCaseImpl}.
 *
 * <p>Cubren la consulta de una conversación por identificador en la capa de aplicación,
 * sustituyendo el puerto de salida {@link ConversationStorage} por un mock de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class SelectConversationByIdUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de conversaciones. */
  @Mock private ConversationStorage conversationStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectConversationByIdUseCaseImpl selectConversationByIdUseCaseImpl;

  /**
   * Crea una conversación de prueba con los valores indicados.
   *
   * @param conversationId identificador de la conversación
   * @param itemId identificador del artículo asociado
   * @return conversación con comprador fijo y fecha de inicio 01/09/2026 10:00
   */
  private Conversation crearConversation(Integer conversationId, Integer itemId) {
    Conversation o = new Conversation();
    o.setConversationId(conversationId);
    o.setItemId(itemId);
    o.setBuyerId(2);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Verifica que se devuelve la conversación existente cuando el id es válido.
   *
   * <p>Entrada: id 1. El mock devuelve la conversación esperada. Se comprueba que el resultado no
   * es nulo y coincide con la conversación almacenada.
   */
  @Test
  @DisplayName("Test caso de uso selectConversationById Ok")
  void selectConversationByIdOkTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // ESPERADO
    Conversation conversationEsperado = crearConversation(1, 10);

    // MOCKS
    when(conversationStorage.findConversationById(conversationIdInput))
        .thenReturn(conversationEsperado);

    // EJECUCIÓN
    Conversation res =
        selectConversationByIdUseCaseImpl.selectConversationById(conversationIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(conversationEsperado, res);
        });
    verify(conversationStorage).findConversationById(conversationIdInput);
  }

  /**
   * Verifica el caso de error cuando la conversación no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link ConversationNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra la conversación con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso selectConversationById Ko")
  void selectConversationByIdKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    when(conversationStorage.findConversationById(conversationIdInput))
        .thenThrow(new ConversationNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> selectConversationByIdUseCaseImpl.selectConversationById(conversationIdInput));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
  }
}
