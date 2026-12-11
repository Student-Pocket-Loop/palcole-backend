package org.vedruna.palcole.domain.ports.inbound.messages;

import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar mensajes de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite recorrer el historial
 * de mensajes junto con sus metadatos de paginación.
 */
public interface SelectAllMessagesUseCase {
  /**
   * Obtiene una página de mensajes.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de mensajes junto con sus metadatos de paginación
   */
  PageModel<Message> selectAllMessages(PageableModel pageableModel);
}
