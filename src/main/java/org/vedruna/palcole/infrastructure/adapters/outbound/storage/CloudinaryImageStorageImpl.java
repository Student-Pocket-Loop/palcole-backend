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

@Component
public class CloudinaryImageStorageImpl implements CloudinaryImageStorage {

  private final String cloudinaryUrl;
  private final Function<String, Cloudinary> cloudinaryFactory;

  @Autowired
  public CloudinaryImageStorageImpl(@Value("${cloudinary.url:}") String cloudinaryUrl) {
    this(cloudinaryUrl, Cloudinary::new);
  }

  CloudinaryImageStorageImpl(String cloudinaryUrl, Function<String, Cloudinary> cloudinaryFactory) {
    this.cloudinaryUrl = cloudinaryUrl;
    this.cloudinaryFactory = cloudinaryFactory;
  }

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
