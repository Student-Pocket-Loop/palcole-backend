package org.vedruna.palcole.domain.ports.inbound.conversations;

import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar conversaciones de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite recorrer los hilos de
 * mensajería existentes con sus metadatos de paginación.
 */
public interface SelectAllConversationsUseCase {
  /**
   * Obtiene una página de conversaciones.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de conversaciones junto con sus metadatos de paginación
   */
  PageModel<Conversation> selectAllConversations(PageableModel pageableModel);
}
