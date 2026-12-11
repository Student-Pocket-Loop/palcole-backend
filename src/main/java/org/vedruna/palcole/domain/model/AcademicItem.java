package org.vedruna.palcole.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

/**
 * Entidad de dominio que representa un artículo académico publicado en el mercado.
 *
 * <p>Contiene la información del artículo (título, descripción, precio, estado y tipo de
 * publicación), el usuario que lo publica, la categoría a la que pertenece, la fecha de publicación
 * y la galería de imágenes asociadas. Es una clase mutable sin dependencias de framework.
 */
public class AcademicItem {
  /** Identificador único del artículo; nulo mientras no se ha persistido. */
  private Integer itemId;

  /** Identificador del estudiante que publica el artículo. */
  private Integer studentId;

  /** Identificador de la categoría a la que pertenece el artículo. */
  private Integer categoryId;

  /** Título del artículo. */
  private String title;

  /** Descripción detallada del artículo; puede ser nula. */
  private String description;

  /** Precio del artículo; por defecto es cero. */
  private BigDecimal price = BigDecimal.ZERO;

  /** Estado de conservación del artículo. */
  private ItemCondition itemCondition;

  /** Tipo de publicación; por defecto {@link ListingType#VENTA}. */
  private ListingType listingType = ListingType.VENTA;

  /** Estado de venta del artículo; por defecto {@link SaleStatus#DISPONIBLE}. */
  private SaleStatus saleStatus = SaleStatus.DISPONIBLE;

  /** Fecha y hora de publicación; se inicializa al construir el objeto. */
  private LocalDateTime publishedAt = LocalDateTime.now();

  /** Galería de imágenes asociadas al artículo. */
  private List<AcademicItemImage> images = new ArrayList<>();

  /** Construye un artículo vacío con los valores por defecto de precio, tipo, estado y fecha. */
  public AcademicItem() {}

  /** Devuelve el identificador único del artículo. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador único del artículo. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /** Devuelve el identificador del estudiante que publica el artículo. */
  public Integer getStudentId() {
    return studentId;
  }

  /** Establece el identificador del estudiante que publica el artículo. */
  public void setStudentId(Integer studentId) {
    this.studentId = studentId;
  }

  /** Devuelve el identificador de la categoría del artículo. */
  public Integer getCategoryId() {
    return categoryId;
  }

  /** Establece el identificador de la categoría del artículo. */
  public void setCategoryId(Integer categoryId) {
    this.categoryId = categoryId;
  }

  /** Devuelve el título del artículo. */
  public String getTitle() {
    return title;
  }

  /** Establece el título del artículo. */
  public void setTitle(String title) {
    this.title = title;
  }

  /** Devuelve la descripción del artículo. */
  public String getDescription() {
    return description;
  }

  /** Establece la descripción del artículo. */
  public void setDescription(String description) {
    this.description = description;
  }

  /** Devuelve el precio del artículo. */
  public BigDecimal getPrice() {
    return price;
  }

  /** Establece el precio del artículo. */
  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  /** Devuelve el estado de conservación del artículo. */
  public ItemCondition getItemCondition() {
    return itemCondition;
  }

  /** Establece el estado de conservación del artículo. */
  public void setItemCondition(ItemCondition itemCondition) {
    this.itemCondition = itemCondition;
  }

  /** Devuelve el tipo de publicación del artículo. */
  public ListingType getListingType() {
    return listingType;
  }

  /** Establece el tipo de publicación del artículo. */
  public void setListingType(ListingType listingType) {
    this.listingType = listingType;
  }

  /** Devuelve el estado de venta del artículo. */
  public SaleStatus getSaleStatus() {
    return saleStatus;
  }

  /** Establece el estado de venta del artículo. */
  public void setSaleStatus(SaleStatus saleStatus) {
    this.saleStatus = saleStatus;
  }

  /** Devuelve la fecha y hora de publicación del artículo. */
  public LocalDateTime getPublishedAt() {
    return publishedAt;
  }

  /** Establece la fecha y hora de publicación del artículo. */
  public void setPublishedAt(LocalDateTime publishedAt) {
    this.publishedAt = publishedAt;
  }

  /** Devuelve la galería de imágenes del artículo. */
  public List<AcademicItemImage> getImages() {
    return images;
  }

  /**
   * Establece la galería de imágenes del artículo.
   *
   * @param images imágenes a asignar; si es {@code null} se usa una lista vacía y, en caso
   *     contrario, se copia para desacoplar la lista recibida
   */
  public void setImages(List<AcademicItemImage> images) {
    this.images = images == null ? new ArrayList<>() : new ArrayList<>(images);
  }

  /**
   * Compara este artículo con otro objeto comprobando que sean del mismo tipo y que todos sus
   * campos coincidan, incluida la galería de imágenes.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambos artículos son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    AcademicItem that = (AcademicItem) o;
    return Objects.equals(itemId, that.itemId)
        && Objects.equals(studentId, that.studentId)
        && Objects.equals(categoryId, that.categoryId)
        && Objects.equals(title, that.title)
        && Objects.equals(description, that.description)
        && Objects.equals(price, that.price)
        && Objects.equals(itemCondition, that.itemCondition)
        && Objects.equals(listingType, that.listingType)
        && Objects.equals(saleStatus, that.saleStatus)
        && Objects.equals(publishedAt, that.publishedAt)
        && Objects.equals(images, that.images);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos del
   * artículo.
   *
   * @return el código hash del artículo
   */
  @Override
  public int hashCode() {
    return Objects.hash(
        itemId,
        studentId,
        categoryId,
        title,
        description,
        price,
        itemCondition,
        listingType,
        saleStatus,
        publishedAt,
        images);
  }
}
