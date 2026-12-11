package org.vedruna.palcole.application.conversations;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Tests unitarios de {@link SelectAllConversationsUseCaseImpl}.
 *
 * <p>Cubren el listado paginado de conversaciones en la capa de aplicación, usando un mock del
 * puerto de salida {@link ConversationStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectAllConversationsUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de conversaciones. */
  @Mock private ConversationStorage conversationStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectAllConversationsUseCaseImpl selectAllConversationsUseCaseImpl;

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
   * Verifica que se devuelve la página de conversaciones proporcionada por el puerto.
   *
   * <p>Entrada: paginación de la página 0 con 10 elementos y orden "UNSORTED". El mock devuelve una
   * página con dos conversaciones y se validan tamaño, total de elementos e igualdad con la página
   * esperada.
   */
  @Test
  @DisplayName("Test caso de uso selectAllConversations Ok")
  void selectAllConversationsOkTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    PageModel<Conversation> pageEsperado =
        new PageModel<>(
            List.of(crearConversation(1, 10), crearConversation(2, 20)), 2, 1, 2, 10, 0);

    // MOCKS
    when(conversationStorage.selectAllConversations(pageableInput)).thenReturn(pageEsperado);

    // EJECUCIÓN
    PageModel<Conversation> res =
        selectAllConversationsUseCaseImpl.selectAllConversations(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(2, res.getTotalElements());
          assertEquals(pageEsperado, res);
        });
    verify(conversationStorage).selectAllConversations(pageableInput);
  }

  /**
   * Verifica el caso de error ante una propiedad de ordenación no válida.
   *
   * <p>Entrada: orden "inexistente: ASC". El mock lanza {@link IllegalArgumentException} con el
   * mensaje "Propiedad de ordenación inválida", que se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso selectAllConversations Ko")
  void selectAllConversationsKoTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "inexistente: ASC");

    // MOCKS
    when(conversationStorage.selectAllConversations(pageableInput))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> selectAllConversationsUseCaseImpl.selectAllConversations(pageableInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
  }
}
