package org.vedruna.palcole.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

/**
 * Vista de dominio resumida de una conversaci��n para la bandeja de entrada.
 *
 * <p>Agrupa los datos que necesita el listado de chats: el interlocutor, el art��culo sobre el que
 * se habla, el rol del usuario autenticado ({@code COMPRA} o {@code VENTA}) y el ��ltimo mensaje.
 */
public class ConversationSummary {

  /** Identificador ��nico de la conversaci��n. */
  private Integer conversationId;

  /** Identificador del art��culo sobre el que trata la conversaci��n. */
  private Integer itemId;

  /** Identificador del usuario comprador. */
  private Integer buyerId;

  /** Identificador del usuario vendedor (propietario del art��culo). */
  private Integer sellerId;

  /** Fecha y hora de inicio de la conversaci��n. */
  private LocalDateTime startedAt;

  /** Rol del usuario autenticado en la conversaci��n: {@code COMPRA} o {@code VENTA}. */
  private String role;

  /** Identificador del otro participante de la conversaci��n. */
  private Integer otherUserId;

  /** Nombre de usuario del otro participante. */
  private String otherUsername;

  /** T��tulo del art��culo. */
  private String itemTitle;

  /** Precio del art��culo. */
  private BigDecimal itemPrice;

  /** Tipo de publicaci��n del art��culo. */
  private ListingType itemListingType;

  /** Estado de venta del art��culo. */
  private SaleStatus itemSaleStatus;

  /** URL de la imagen principal del art��culo. */
  private String itemImageUrl;

  /** ��ltimo mensaje de la conversaci��n, o {@code null} si a��n no hay mensajes. */
  private Message lastMessage;

  /** Construye un resumen vac��o. */
  public ConversationSummary() {}

  /**
   * Construye un resumen completo de una conversaci��n.
   *
   * @param conversationId identificador de la conversaci��n
   * @param itemId identificador del art��culo
   * @param buyerId identificador del comprador
   * @param sellerId identificador del vendedor
   * @param startedAt fecha de inicio
   * @param role rol del usuario autenticado
   * @param otherUserId identificador del interlocutor
   * @param otherUsername nombre del interlocutor
   * @param itemTitle t��tulo del art��culo
   * @param itemPrice precio del art��culo
   * @param itemListingType tipo de publicaci��n
   * @param itemSaleStatus estado de venta
   * @param itemImageUrl imagen principal
   * @param lastMessage ��ltimo mensaje
   */
  public ConversationSummary(
      Integer conversationId,
      Integer itemId,
      Integer buyerId,
      Integer sellerId,
      LocalDateTime startedAt,
      String role,
      Integer otherUserId,
      String otherUsername,
      String itemTitle,
      BigDecimal itemPrice,
      ListingType itemListingType,
      SaleStatus itemSaleStatus,
      String itemImageUrl,
      Message lastMessage) {
    this.conversationId = conversationId;
    this.itemId = itemId;
    this.buyerId = buyerId;
    this.sellerId = sellerId;
    this.startedAt = startedAt;
    this.role = role;
    this.otherUserId = otherUserId;
    this.otherUsername = otherUsername;
    this.itemTitle = itemTitle;
    this.itemPrice = itemPrice;
    this.itemListingType = itemListingType;
    this.itemSaleStatus = itemSaleStatus;
    this.itemImageUrl = itemImageUrl;
    this.lastMessage = lastMessage;
  }

  /** Devuelve el identificador de la conversaci��n. */
  public Integer getConversationId() {
    return conversationId;
  }

  /** Establece el identificador de la conversaci��n. */
  public void setConversationId(Integer conversationId) {
    this.conversationId = conversationId;
  }

  /** Devuelve el identificador del art��culo. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador del art��culo. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /** Devuelve el identificador del comprador. */
  public Integer getBuyerId() {
    return buyerId;
  }

  /** Establece el identificador del comprador. */
  public void setBuyerId(Integer buyerId) {
    this.buyerId = buyerId;
  }

  /** Devuelve el identificador del vendedor. */
  public Integer getSellerId() {
    return sellerId;
  }

  /** Establece el identificador del vendedor. */
  public void setSellerId(Integer sellerId) {
    this.sellerId = sellerId;
  }

  /** Devuelve la fecha de inicio de la conversaci��n. */
  public LocalDateTime getStartedAt() {
    return startedAt;
  }

  /** Establece la fecha de inicio de la conversaci��n. */
  public void setStartedAt(LocalDateTime startedAt) {
    this.startedAt = startedAt;
  }

  /** Devuelve el rol del usuario autenticado. */
  public String getRole() {
    return role;
  }

  /** Establece el rol del usuario autenticado. */
  public void setRole(String role) {
    this.role = role;
  }

  /** Devuelve el identificador del interlocutor. */
  public Integer getOtherUserId() {
    return otherUserId;
  }

  /** Establece el identificador del interlocutor. */
  public void setOtherUserId(Integer otherUserId) {
    this.otherUserId = otherUserId;
  }

  /** Devuelve el nombre del interlocutor. */
  public String getOtherUsername() {
    return otherUsername;
  }

  /** Establece el nombre del interlocutor. */
  public void setOtherUsername(String otherUsername) {
    this.otherUsername = otherUsername;
  }

  /** Devuelve el t��tulo del art��culo. */
  public String getItemTitle() {
    return itemTitle;
  }

  /** Establece el t��tulo del art��culo. */
  public void setItemTitle(String itemTitle) {
    this.itemTitle = itemTitle;
  }

  /** Devuelve el precio del art��culo. */
  public BigDecimal getItemPrice() {
    return itemPrice;
  }

  /** Establece el precio del art��culo. */
  public void setItemPrice(BigDecimal itemPrice) {
    this.itemPrice = itemPrice;
  }

  /** Devuelve el tipo de publicaci��n del art��culo. */
  public ListingType getItemListingType() {
    return itemListingType;
  }

  /** Establece el tipo de publicaci��n del art��culo. */
  public void setItemListingType(ListingType itemListingType) {
    this.itemListingType = itemListingType;
  }

  /** Devuelve el estado de venta del art��culo. */
  public SaleStatus getItemSaleStatus() {
    return itemSaleStatus;
  }

  /** Establece el estado de venta del art��culo. */
  public void setItemSaleStatus(SaleStatus itemSaleStatus) {
    this.itemSaleStatus = itemSaleStatus;
  }

  /** Devuelve la imagen principal del art��culo. */
  public String getItemImageUrl() {
    return itemImageUrl;
  }

  /** Establece la imagen principal del art��culo. */
  public void setItemImageUrl(String itemImageUrl) {
    this.itemImageUrl = itemImageUrl;
  }

  /** Devuelve el ��ltimo mensaje de la conversaci��n. */
  public Message getLastMessage() {
    return lastMessage;
  }

  /** Establece el ��ltimo mensaje de la conversaci��n. */
  public void setLastMessage(Message lastMessage) {
    this.lastMessage = lastMessage;
  }

  /**
   * Devuelve la marca temporal de actividad de la conversaci��n, usando el ��ltimo mensaje si
   * existe y, en caso contrario, la fecha de inicio.
   *
   * @return fecha de la ��ltima actividad
   */
  public LocalDateTime getActivityAt() {
    return lastMessage != null && lastMessage.getSentAt() != null
        ? lastMessage.getSentAt()
        : startedAt;
  }
}
