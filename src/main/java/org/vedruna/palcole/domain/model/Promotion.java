package org.vedruna.palcole.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad de dominio que representa una promoción o descuento sobre productos.
 *
 * <p>Describe el título y la descripción de la promoción, los precios original y con descuento, el
 * porcentaje de descuento, el código promocional opcional, la categoría a la que aplica y el
 * periodo de vigencia definido por sus fechas de inicio y fin. Es una clase mutable sin
 * dependencias de framework.
 */
public class Promotion {
  /** Identificador único de la promoción; nulo mientras no se ha persistido. */
  private Integer promotionId;

  /** Identificador de la categoría a la que aplica la promoción. */
  private Integer categoryId;

  /** Título descriptivo de la promoción. */
  private String title;

  /** Descripción detallada de la promoción; puede ser nula. */
  private String description;

  /** Precio original del producto antes del descuento. */
  private BigDecimal originalPrice;

  /** Precio final del producto tras aplicar el descuento. */
  private BigDecimal discountPrice;

  /** Porcentaje de descuento aplicado sobre el precio original. */
  private int discountPercentage;

  /** Código promocional canjeable; puede ser nulo. */
  private String promoCode;

  /** Fecha de inicio de la vigencia de la promoción. */
  private LocalDate startDate;

  /** Fecha de fin de la vigencia de la promoción. */
  private LocalDate endDate;

  /** Construye una promoción vacía. */
  public Promotion() {}

  /** Devuelve el identificador único de la promoción. */
  public Integer getPromotionId() {
    return promotionId;
  }

  /** Establece el identificador único de la promoción. */
  public void setPromotionId(Integer promotionId) {
    this.promotionId = promotionId;
  }

  /** Devuelve el identificador de la categoría de la promoción. */
  public Integer getCategoryId() {
    return categoryId;
  }

  /** Establece el identificador de la categoría de la promoción. */
  public void setCategoryId(Integer categoryId) {
    this.categoryId = categoryId;
  }

  /** Devuelve el título de la promoción. */
  public String getTitle() {
    return title;
  }

  /** Establece el título de la promoción. */
  public void setTitle(String title) {
    this.title = title;
  }

  /** Devuelve la descripción de la promoción. */
  public String getDescription() {
    return description;
  }

  /** Establece la descripción de la promoción. */
  public void setDescription(String description) {
    this.description = description;
  }

  /** Devuelve el precio original antes del descuento. */
  public BigDecimal getOriginalPrice() {
    return originalPrice;
  }

  /** Establece el precio original antes del descuento. */
  public void setOriginalPrice(BigDecimal originalPrice) {
    this.originalPrice = originalPrice;
  }

  /** Devuelve el precio final tras aplicar el descuento. */
  public BigDecimal getDiscountPrice() {
    return discountPrice;
  }

  /** Establece el precio final tras aplicar el descuento. */
  public void setDiscountPrice(BigDecimal discountPrice) {
    this.discountPrice = discountPrice;
  }

  /** Devuelve el porcentaje de descuento aplicado. */
  public int getDiscountPercentage() {
    return discountPercentage;
  }

  /** Establece el porcentaje de descuento aplicado. */
  public void setDiscountPercentage(int discountPercentage) {
    this.discountPercentage = discountPercentage;
  }

  /** Devuelve el código promocional de la promoción. */
  public String getPromoCode() {
    return promoCode;
  }

  /** Establece el código promocional de la promoción. */
  public void setPromoCode(String promoCode) {
    this.promoCode = promoCode;
  }

  /** Devuelve la fecha de inicio de la promoción. */
  public LocalDate getStartDate() {
    return startDate;
  }

  /** Establece la fecha de inicio de la promoción. */
  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }

  /** Devuelve la fecha de fin de la promoción. */
  public LocalDate getEndDate() {
    return endDate;
  }

  /** Establece la fecha de fin de la promoción. */
  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }

  /**
   * Compara esta promoción con otro objeto comprobando que sean del mismo tipo y que todos sus
   * campos coincidan.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas promociones son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Promotion that = (Promotion) o;
    return Objects.equals(promotionId, that.promotionId)
        && Objects.equals(categoryId, that.categoryId)
        && Objects.equals(title, that.title)
        && Objects.equals(description, that.description)
        && Objects.equals(originalPrice, that.originalPrice)
        && Objects.equals(discountPrice, that.discountPrice)
        && Objects.equals(discountPercentage, that.discountPercentage)
        && Objects.equals(promoCode, that.promoCode)
        && Objects.equals(startDate, that.startDate)
        && Objects.equals(endDate, that.endDate);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos de la
   * promoción.
   *
   * @return el código hash de la promoción
   */
  @Override
  public int hashCode() {
    return Objects.hash(
        promotionId,
        categoryId,
        title,
        description,
        originalPrice,
        discountPrice,
        discountPercentage,
        promoCode,
        startDate,
        endDate);
  }
}
