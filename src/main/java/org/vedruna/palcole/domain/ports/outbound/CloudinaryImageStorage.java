package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/** Puerto de salida para la subida y eliminación de imágenes en Cloudinary. */
public interface CloudinaryImageStorage {

  /**
   * Sube una imagen a Cloudinary asociándola a un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @param imageUpload datos del archivo de imagen a subir.
   * @return metadatos de la imagen subida.
   */
  AcademicItemImage upload(Integer itemId, AcademicItemImageUpload imageUpload);

  /**
   * Elimina una imagen de Cloudinary a partir de su identificador público.
   *
   * @param cloudinaryPublicId identificador público de la imagen en Cloudinary.
   */
  void delete(String cloudinaryPublicId);
}
