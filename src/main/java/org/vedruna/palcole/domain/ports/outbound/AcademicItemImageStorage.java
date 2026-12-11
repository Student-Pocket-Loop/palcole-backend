package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/** Puerto de salida para el almacenamiento y gestión de imágenes de artículos académicos. */
public interface AcademicItemImageStorage {

  /**
   * Inserta y asocia una lista de imágenes a un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @param imageUploads lista de imágenes a subir y registrar.
   * @return lista de imágenes registradas.
   */
  List<AcademicItemImage> insertImages(Integer itemId, List<AcademicItemImageUpload> imageUploads);

  /**
   * Obtiene todas las imágenes asociadas a un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @return lista de imágenes del artículo.
   */
  List<AcademicItemImage> selectAllByItemId(Integer itemId);

  /**
   * Busca una imagen específica perteneciente a un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @param imageId identificador de la imagen.
   * @return la imagen encontrada.
   */
  AcademicItemImage findById(Integer itemId, Integer imageId);

  /**
   * Actualiza una imagen existente de un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @param imageId identificador de la imagen a actualizar.
   * @param imageUpload nuevos datos y archivo de imagen.
   * @return la imagen actualizada.
   */
  AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload);

  /**
   * Elimina una imagen asociada a un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @param imageId identificador de la imagen a eliminar.
   */
  void deleteImage(Integer itemId, Integer imageId);

  /**
   * Elimina de Cloudinary las imágenes indicadas.
   *
   * @param images lista de imágenes cuyos recursos remotos deben eliminarse.
   */
  void deleteCloudinaryImages(List<AcademicItemImage> images);
}
