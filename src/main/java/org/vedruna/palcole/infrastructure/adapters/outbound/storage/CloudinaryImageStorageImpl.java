package org.vedruna.palcole.infrastructure.adapters.outbound.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.outbound.CloudinaryImageStorage;

/** Implementación del puerto de almacenamiento de imágenes usando Cloudinary. */
@Component
public class CloudinaryImageStorageImpl implements CloudinaryImageStorage {

  private final String cloudinaryUrl;
  private final Function<String, Cloudinary> cloudinaryFactory;

  /**
   * Crea una instancia configurada con la URL de conexión de Cloudinary.
   *
   * @param cloudinaryUrl URL de configuración de Cloudinary.
   */
  @Autowired
  public CloudinaryImageStorageImpl(@Value("${cloudinary.url:}") String cloudinaryUrl) {
    this(cloudinaryUrl, Cloudinary::new);
  }

  CloudinaryImageStorageImpl(String cloudinaryUrl, Function<String, Cloudinary> cloudinaryFactory) {
    this.cloudinaryUrl = cloudinaryUrl;
    this.cloudinaryFactory = cloudinaryFactory;
  }

  /**
   * Sube una imagen de artículo académico a Cloudinary.
   *
   * @param itemId identificador del artículo académico asociado.
   * @param imageUpload datos binarios y metadatos de la imagen a subir.
   * @return modelo de imagen con el identificador público y la URL segura generada.
   * @throws IllegalStateException si falla la subida o Cloudinary no devuelve la referencia
   *     completa.
   */
  @Override
  @SuppressWarnings("unchecked")
  public AcademicItemImage upload(Integer itemId, AcademicItemImageUpload imageUpload) {
    Map<String, Object> result;
    try {
      result =
          cloudinaryFactory
              .apply(requireCloudinaryUrl())
              .uploader()
              .upload(
                  imageUpload.getContent(),
                  ObjectUtils.asMap(
                      "folder",
                      "palcole/academic-items/" + itemId,
                      "public_id",
                      UUID.randomUUID().toString(),
                      "resource_type",
                      "image"));
    } catch (IOException exception) {
      throw new IllegalStateException("No se pudo subir la imagen a Cloudinary", exception);
    }

    Object publicId = result.get("public_id");
    Object secureUrl = result.get("secure_url");
    if (!(publicId instanceof String) || !(secureUrl instanceof String)) {
      throw new IllegalStateException("Cloudinary no devolvió la referencia completa de la imagen");
    }

    AcademicItemImage image = new AcademicItemImage();
    image.setCloudinaryPublicId((String) publicId);
    image.setImageUrl((String) secureUrl);
    return image;
  }

  /**
   * Elimina una imagen almacenada en Cloudinary a partir de su identificador público.
   *
   * @param cloudinaryPublicId identificador público de la imagen en Cloudinary.
   * @throws IllegalStateException si falla la eliminación o Cloudinary no confirma la operación.
   */
  @Override
  public void delete(String cloudinaryPublicId) {
    try {
      Map<?, ?> result =
          cloudinaryFactory
              .apply(requireCloudinaryUrl())
              .uploader()
              .destroy(cloudinaryPublicId, ObjectUtils.asMap("resource_type", "image"));
      Object status = result.get("result");
      if (!"ok".equals(status) && !"not found".equals(status)) {
        throw new IllegalStateException("Cloudinary no confirmó la eliminación de la imagen");
      }
    } catch (IOException exception) {
      throw new IllegalStateException("No se pudo eliminar la imagen de Cloudinary", exception);
    }
  }

  private String requireCloudinaryUrl() {
    if (cloudinaryUrl == null || cloudinaryUrl.isBlank()) {
      throw new IllegalStateException("Configura la variable de entorno CLOUDINARY_URL");
    }
    return cloudinaryUrl;
  }
}
