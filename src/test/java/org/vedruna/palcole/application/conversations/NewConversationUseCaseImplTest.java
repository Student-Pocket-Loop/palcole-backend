package org.vedruna.palcole.application.conversations;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Tests unitarios de {@link NewConversationUseCaseImpl}.
 *
 * <p>Cubren la creación de conversaciones en la capa de aplicación, simulando el puerto de salida
 * {@link ConversationStorage} con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class NewConversationUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de conversaciones. */
  @Mock private ConversationStorage conversationStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private NewConversationUseCaseImpl newConversationUseCaseImpl;

  /**
   * Crea una conversación de prueba con los valores indicados.
   *
   * @param conversationId identificador de la conversación (nulo si aún no está persistida)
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
   * Verifica que la conversación se crea correctamente.
   *
   * <p>Entrada: conversación sin id para el artículo 10. El mock devuelve la conversación
   * persistida con id 3; se comprueba que el resultado coincide y tiene fecha de inicio.
   */
  @Test
  @DisplayName("Test caso de uso newConversation Ok")
  void newConversationOkTest() {

    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // ESPERADO
    Conversation conversationEsperado = crearConversation(3, 10);

    // MOCKS
    Conversation conversationCreadoMock = crearConversation(3, 10);

    when(conversationStorage.findConversationByItemAndBuyer(10, 2)).thenReturn(Optional.empty());
    when(conversationStorage.insertConversation(newConversationInput))
        .thenReturn(conversationCreadoMock);

    // EJECUCIÓN
    Conversation res = newConversationUseCaseImpl.newConversation(newConversationInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(conversationEsperado, res);
          assertNotNull(res.getStartedAt());
        });
    verify(conversationStorage).insertConversation(newConversationInput);
  }

  /** Comprueba que volver a contactar por el mismo artículo reutiliza la conversación. */
  @Test
  @DisplayName("Test caso de uso newConversation reutiliza la conversación existente")
  void newConversationExistingTest() {
    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // MOCKS
    Conversation conversationExistente = crearConversation(3, 10);
    when(conversationStorage.findConversationByItemAndBuyer(10, 2))
        .thenReturn(Optional.of(conversationExistente));

    // EJECUCIÓN
    Conversation res = newConversationUseCaseImpl.newConversation(newConversationInput);

    // VALIDACIONES
    assertSame(conversationExistente, res);
    assertEquals(LocalDateTime.of(2026, 9, 1, 10, 0), res.getStartedAt());
    verify(conversationStorage, never()).insertConversation(any());
  }

  /**
   * Verifica el caso de error por conflicto de integridad al insertar.
   *
   * <p>Entrada: conversación sin id para el artículo 10. El mock lanza {@link
   * DataIntegrityViolationException} con el mensaje "Conflicto con los datos existentes", que se
   * propaga y se verifica como no nulo.
   */
  @Test
  @DisplayName("Test caso de uso newConversation Ko")
  void newConversationKoTest() {

    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // MOCKS
    when(conversationStorage.insertConversation(newConversationInput))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> newConversationUseCaseImpl.newConversation(newConversationInput));

    assertNotNull(ex.getMessage());
    verify(conversationStorage).insertConversation(newConversationInput);
  }
}
