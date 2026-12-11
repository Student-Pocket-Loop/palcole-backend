package org.vedruna.palcole.domain.model;

import java.util.Objects;

/**
 * Entidad de dominio que representa una imagen asociada a un artículo académico.
 *
 * <p>Guarda los datos necesarios para localizar y mostrar la imagen alojada en Cloudinary: el
 * identificador público del recurso, la URL de acceso y la posición que ocupa dentro de la galería
 * del artículo. Es una clase mutable sin dependencias de framework.
 */
public class AcademicItemImage {
  /** Identificador único de la imagen; nulo mientras no se ha persistido. */
  private Integer imageId;

  /** Identificador del artículo al que pertenece la imagen. */
  private Integer itemId;

  /** Identificador público del recurso en Cloudinary, usado para borrarlo o transformarlo. */
  private String cloudinaryPublicId;

  /** URL desde la que se puede visualizar la imagen. */
  private String imageUrl;

  /** Posición de la imagen dentro de la galería del artículo. */
  private Integer position;

  /** Construye una imagen de artículo vacía. */
  public AcademicItemImage() {}

  /** Devuelve el identificador único de la imagen. */
  public Integer getImageId() {
    return imageId;
  }

  /** Establece el identificador único de la imagen. */
  public void setImageId(Integer imageId) {
    this.imageId = imageId;
  }

  /** Devuelve el identificador del artículo al que pertenece la imagen. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador del artículo al que pertenece la imagen. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /** Devuelve el identificador público del recurso en Cloudinary. */
  public String getCloudinaryPublicId() {
    return cloudinaryPublicId;
  }

  /** Establece el identificador público del recurso en Cloudinary. */
  public void setCloudinaryPublicId(String cloudinaryPublicId) {
    this.cloudinaryPublicId = cloudinaryPublicId;
  }

  /** Devuelve la URL de la imagen. */
  public String getImageUrl() {
    return imageUrl;
  }

  /** Establece la URL de la imagen. */
  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  /** Devuelve la posición de la imagen en la galería. */
  public Integer getPosition() {
    return position;
  }

  /** Establece la posición de la imagen en la galería. */
  public void setPosition(Integer position) {
    this.position = position;
  }

  /**
   * Compara esta imagen con otro objeto comprobando que sean del mismo tipo y que todos sus campos
   * coincidan.
   *
   * @param other objeto con el que se compara
   * @return {@code true} si ambas imágenes son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object other) {
    if (this == other) return true;
    if (other == null || getClass() != other.getClass()) return false;
    AcademicItemImage that = (AcademicItemImage) other;
    return Objects.equals(imageId, that.imageId)
        && Objects.equals(itemId, that.itemId)
        && Objects.equals(cloudinaryPublicId, that.cloudinaryPublicId)
        && Objects.equals(imageUrl, that.imageUrl)
        && Objects.equals(position, that.position);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos de la
   * imagen.
   *
   * @return el código hash de la imagen
   */
  @Override
  public int hashCode() {
    return Objects.hash(imageId, itemId, cloudinaryPublicId, imageUrl, position);
  }
}
