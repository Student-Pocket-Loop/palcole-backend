package org.vedruna.palcole.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad de dominio que representa una conversación entre un comprador y el vendedor de un
 * artículo.
 *
 * <p>Vincula la conversación con el artículo sobre el que se negocia y con el usuario comprador que
 * la inicia, y registra la fecha y hora de inicio. Es una clase mutable sin dependencias de
 * framework.
 */
public class Conversation {
  /** Identificador único de la conversación; nulo mientras no se ha persistido. */
  private Integer conversationId;

  /** Identificador del artículo sobre el que trata la conversación. */
  private Integer itemId;

  /** Identificador del usuario comprador que inicia la conversación. */
  private Integer buyerId;

  /** Fecha y hora de inicio; se inicializa al construir el objeto. */
  private LocalDateTime startedAt = LocalDateTime.now();

  /** Construye una conversación vacía con la fecha de inicio actual. */
  public Conversation() {}

  /** Devuelve el identificador único de la conversación. */
  public Integer getConversationId() {
    return conversationId;
  }

  /** Establece el identificador único de la conversación. */
  public void setConversationId(Integer conversationId) {
    this.conversationId = conversationId;
  }

  /** Devuelve el identificador del artículo de la conversación. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador del artículo de la conversación. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /** Devuelve el identificador del usuario comprador. */
  public Integer getBuyerId() {
    return buyerId;
  }

  /** Establece el identificador del usuario comprador. */
  public void setBuyerId(Integer buyerId) {
    this.buyerId = buyerId;
  }

  /** Devuelve la fecha y hora de inicio de la conversación. */
  public LocalDateTime getStartedAt() {
    return startedAt;
  }

  /** Establece la fecha y hora de inicio de la conversación. */
  public void setStartedAt(LocalDateTime startedAt) {
    this.startedAt = startedAt;
  }

  /**
   * Compara esta conversación con otro objeto comprobando que sean del mismo tipo y que todos sus
   * campos coincidan.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas conversaciones son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Conversation that = (Conversation) o;
    return Objects.equals(conversationId, that.conversationId)
        && Objects.equals(itemId, that.itemId)
        && Objects.equals(buyerId, that.buyerId)
        && Objects.equals(startedAt, that.startedAt);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos de la
   * conversación.
   *
   * @return el código hash de la conversación
   */
  @Override
  public int hashCode() {
    return Objects.hash(conversationId, itemId, buyerId, startedAt);
  }
}
