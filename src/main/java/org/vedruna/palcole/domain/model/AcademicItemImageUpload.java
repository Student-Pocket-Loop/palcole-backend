package org.vedruna.palcole.domain.model;

/**
 * Modelo de solo lectura que agrupa el contenido binario de una imagen de artículo junto con su
 * tipo MIME.
 *
 * <p>Se emplea para transportar la imagen desde la capa de entrada hasta el servicio que la sube al
 * almacenamiento externo. Es una clase inmutable: los campos se asignan solo en el constructor y el
 * array de bytes se copia defensivamente en la entrada y en la salida para evitar mutaciones
 * externas.
 */
public class AcademicItemImageUpload {
  /** Contenido binario de la imagen, almacenado como una copia defensiva. */
  private final byte[] content;

  /** Tipo MIME de la imagen, por ejemplo {@code image/png}. */
  private final String contentType;

  /**
   * Construye la carga de una imagen de artículo.
   *
   * @param content contenido binario de la imagen; se clona para conservar una copia propia
   * @param contentType tipo MIME de la imagen
   */
  public AcademicItemImageUpload(byte[] content, String contentType) {
    this.content = content.clone();
    this.contentType = contentType;
  }

  /** Devuelve una copia del contenido binario de la imagen. */
  public byte[] getContent() {
    return content.clone();
  }

  /** Devuelve el tipo MIME de la imagen. */
  public String getContentType() {
    return contentType;
  }
}
