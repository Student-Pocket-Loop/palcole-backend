package org.vedruna.palcole.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad de dominio que representa un mensaje enviado dentro de una conversación.
 *
 * <p>Vincula el mensaje con su conversación y con el usuario que lo envía, y almacena el contenido
 * textual junto con la fecha y hora de envío. Es una clase mutable sin dependencias de framework.
 */
public class Message {
  /** Identificador único del mensaje; nulo mientras no se ha persistido. */
  private Integer messageId;

  /** Identificador de la conversación a la que pertenece el mensaje. */
  private Integer conversationId;

  /** Identificador del usuario que envía el mensaje. */
  private Integer senderId;

  /** Contenido textual del mensaje. */
  private String content;

  /** Fecha y hora de envío; se inicializa al construir el objeto. */
  private LocalDateTime sentAt = LocalDateTime.now();

  /** Construye un mensaje vacío con la fecha de envío actual. */
  public Message() {}

  /** Devuelve el identificador único del mensaje. */
  public Integer getMessageId() {
    return messageId;
  }

  /** Establece el identificador único del mensaje. */
  public void setMessageId(Integer messageId) {
    this.messageId = messageId;
  }

  /** Devuelve el identificador de la conversación del mensaje. */
  public Integer getConversationId() {
    return conversationId;
  }

  /** Establece el identificador de la conversación del mensaje. */
  public void setConversationId(Integer conversationId) {
    this.conversationId = conversationId;
  }

  /** Devuelve el identificador del usuario que envía el mensaje. */
  public Integer getSenderId() {
    return senderId;
  }

  /** Establece el identificador del usuario que envía el mensaje. */
  public void setSenderId(Integer senderId) {
    this.senderId = senderId;
  }

  /** Devuelve el contenido textual del mensaje. */
  public String getContent() {
    return content;
  }

  /** Establece el contenido textual del mensaje. */
  public void setContent(String content) {
    this.content = content;
  }

  /** Devuelve la fecha y hora de envío del mensaje. */
  public LocalDateTime getSentAt() {
    return sentAt;
  }

  /** Establece la fecha y hora de envío del mensaje. */
  public void setSentAt(LocalDateTime sentAt) {
    this.sentAt = sentAt;
  }

  /**
   * Compara este mensaje con otro objeto comprobando que sean del mismo tipo y que todos sus campos
   * coincidan.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambos mensajes son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Message that = (Message) o;
    return Objects.equals(messageId, that.messageId)
        && Objects.equals(conversationId, that.conversationId)
        && Objects.equals(senderId, that.senderId)
        && Objects.equals(content, that.content)
        && Objects.equals(sentAt, that.sentAt);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos del
   * mensaje.
   *
   * @return el código hash del mensaje
   */
  @Override
  public int hashCode() {
    return Objects.hash(messageId, conversationId, senderId, content, sentAt);
  }
}
