package org.vedruna.palcole.application.conversations;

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
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Tests unitarios de {@link SelectMyConversationsUseCaseImpl}.
 *
 * <p>Cubren la consulta de la bandeja de entrada en la capa de aplicación, simulando el puerto de
 * salida {@link ConversationStorage} con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class SelectMyConversationsUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de conversaciones. */
  @Mock private ConversationStorage conversationStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectMyConversationsUseCaseImpl selectMyConversationsUseCaseImpl;

  /**
   * Crea un resumen de conversación de prueba.
   *
   * @param conversationId identificador de la conversación
   * @return resumen con fecha de inicio 01/09/2026 10:00
   */
  private ConversationSummary crearSummary(Integer conversationId) {
    ConversationSummary o = new ConversationSummary();
    o.setConversationId(conversationId);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /** Verifica que se devuelven los resúmenes proporcionados por el puerto. */
  @Test
  @DisplayName("Test caso de uso selectMyConversations Ok")
  void selectMyConversationsOkTest() {

    // INPUT
    Integer userIdInput = 2;

    // ESPERADO
    List<ConversationSummary> resumenesEsperados = List.of(crearSummary(1), crearSummary(2));

    // MOCKS
    when(conversationStorage.selectConversationsByUser(userIdInput)).thenReturn(resumenesEsperados);

    // EJECUCIÓN
    List<ConversationSummary> res =
        selectMyConversationsUseCaseImpl.selectMyConversations(userIdInput);

    // VALIDACIONES
    assertEquals(resumenesEsperados, res);
    verify(conversationStorage).selectConversationsByUser(userIdInput);
  }

  /** Verifica que un usuario sin conversaciones devuelve una lista vacía. */
  @Test
  @DisplayName("Test caso de uso selectMyConversations vacío")
  void selectMyConversationsEmptyTest() {

    // INPUT
    Integer userIdInput = 2;

    // MOCKS
    when(conversationStorage.selectConversationsByUser(userIdInput)).thenReturn(List.of());

    // EJECUCIÓN
    List<ConversationSummary> res =
        selectMyConversationsUseCaseImpl.selectMyConversations(userIdInput);

    // VALIDACIONES
    assertTrue(res.isEmpty());
  }
}
