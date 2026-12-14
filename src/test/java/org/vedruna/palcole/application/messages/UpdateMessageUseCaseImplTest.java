package org.vedruna.palcole.application.messages;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/** Prueba unitaria de {@link UpdateMessageUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class UpdateMessageUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private MessageStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private UpdateMessageUseCaseImpl useCase;

  /** Comprueba que se delega la edición del contenido del mensaje indicado. */
  @Test
  void delegatesToStorage() {
    Message input = new Message();
    input.setContent("Mensaje corregido");
    Message expected = new Message();
    expected.setMessageId(5);
    expected.setContent(input.getContent());
    when(storage.updateMessage(5, input)).thenReturn(expected);

    assertSame(expected, useCase.updateMessage(5, input));
  }
}
