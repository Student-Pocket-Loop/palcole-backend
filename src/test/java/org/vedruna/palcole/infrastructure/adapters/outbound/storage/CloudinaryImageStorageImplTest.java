package org.vedruna.palcole.infrastructure.adapters.outbound.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/**
 * Tests unitarios de {@link CloudinaryImageStorageImpl}, adaptador de almacenamiento de imágenes en
 * Cloudinary.
 */
@ExtendWith(MockitoExtension.class)
class CloudinaryImageStorageImplTest {

  private static final String CONFIGURED_URL = "cloudinary://test-key:test-secret@test-cloud";

  @Mock private Cloudinary cloudinary;
  @Mock private Uploader uploader;

  /**
   * Comprueba que la subida devuelve las referencias de Cloudinary y utiliza la carpeta del
   * artículo.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void uploadReturnsCloudinaryReferencesAndUsesItemFolder() throws IOException {
    AcademicItemImageUpload upload = new AcademicItemImageUpload(new byte[] {1, 2, 3}, "image/png");
    when(uploader.upload(any(), anyMap()))
        .thenReturn(
            Map.of(
                "public_id", "palcole/academic-items/42/image-id",
                "secure_url", "https://res.cloudinary.com/test/image/upload/image-id.png"));

    AcademicItemImage result = createStorage().upload(42, upload);

    assertEquals("palcole/academic-items/42/image-id", result.getCloudinaryPublicId());
    assertEquals("https://res.cloudinary.com/test/image/upload/image-id.png", result.getImageUrl());
    ArgumentCaptor<byte[]> contentCaptor = ArgumentCaptor.forClass(byte[].class);
    ArgumentCaptor<Map<String, Object>> optionsCaptor = ArgumentCaptor.forClass(Map.class);
    verify(uploader).upload(contentCaptor.capture(), optionsCaptor.capture());
    assertEquals(upload.getContent().length, contentCaptor.getValue().length);
    assertEquals("palcole/academic-items/42", optionsCaptor.getValue().get("folder"));
    assertEquals("image", optionsCaptor.getValue().get("resource_type"));
    UUID.fromString((String) optionsCaptor.getValue().get("public_id"));
  }

  /**
   * Comprueba que la subida rechaza una respuesta de Cloudinary sin {@code public_id}.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void uploadRejectsResponseMissingPublicId() throws IOException {
    when(uploader.upload(any(), anyMap()))
        .thenReturn(Map.of("secure_url", "https://res.cloudinary.com/test/image.png"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () ->
                createStorage()
                    .upload(42, new AcademicItemImageUpload(new byte[] {1}, "image/png")));

    assertEquals(
        "Cloudinary no devolvió la referencia completa de la imagen", exception.getMessage());
  }

  /**
   * Comprueba que la subida rechaza una respuesta de Cloudinary sin {@code secure_url}.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void uploadRejectsResponseMissingSecureUrl() throws IOException {
    when(uploader.upload(any(), anyMap())).thenReturn(Map.of("public_id", "image-id"));

    assertThrows(
        IllegalStateException.class,
        () -> createStorage().upload(42, new AcademicItemImageUpload(new byte[] {1}, "image/png")));
  }

  /**
   * Comprueba que la subida encapsula los fallos de entrada/salida de Cloudinary en una excepción
   * de estado ilegal.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void uploadWrapsCloudinaryIoFailure() throws IOException {
    IOException cloudinaryFailure = new IOException("upload failed");
    when(uploader.upload(any(), anyMap())).thenThrow(cloudinaryFailure);

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () ->
                createStorage()
                    .upload(42, new AcademicItemImageUpload(new byte[] {1}, "image/png")));

    assertEquals("No se pudo subir la imagen a Cloudinary", exception.getMessage());
    assertEquals(cloudinaryFailure, exception.getCause());
  }

  /**
   * Comprueba que la eliminación acepta tanto respuestas exitosas como imágenes ya inexistentes.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void deleteAcceptsSuccessfulAndAlreadyMissingImages() throws IOException {
    when(uploader.destroy(eq("image-id"), anyMap()))
        .thenReturn(Map.of("result", "ok"))
        .thenReturn(Map.of("result", "not found"));
    CloudinaryImageStorageImpl storage = createStorage();

    storage.delete("image-id");
    storage.delete("image-id");

    verify(uploader, times(2)).destroy(eq("image-id"), anyMap());
  }

  /**
   * Comprueba que la eliminación rechaza un resultado de Cloudinary no confirmado.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void deleteRejectsUnconfirmedCloudinaryResult() throws IOException {
    when(uploader.destroy(eq("image-id"), anyMap())).thenReturn(Map.of("result", "error"));

    IllegalStateException exception =
        assertThrows(IllegalStateException.class, () -> createStorage().delete("image-id"));

    assertEquals("Cloudinary no confirmó la eliminación de la imagen", exception.getMessage());
  }

  /**
   * Comprueba que la eliminación encapsula los fallos de entrada/salida de Cloudinary.
   *
   * @throws IOException si se produce un error de entrada/salida simulado
   */
  @Test
  void deleteWrapsCloudinaryIoFailure() throws IOException {
    IOException cloudinaryFailure = new IOException("delete failed");
    when(uploader.destroy(eq("image-id"), anyMap())).thenThrow(cloudinaryFailure);

    IllegalStateException exception =
        assertThrows(IllegalStateException.class, () -> createStorage().delete("image-id"));

    assertEquals("No se pudo eliminar la imagen de Cloudinary", exception.getMessage());
    assertEquals(cloudinaryFailure, exception.getCause());
  }

  /** Comprueba que tanto la subida como la eliminación exigen una URL de Cloudinary configurada. */
  @Test
  void uploadAndDeleteRequireConfiguredUrl() {
    CloudinaryImageStorageImpl storage = new CloudinaryImageStorageImpl("", ignored -> cloudinary);

    assertThrows(
        IllegalStateException.class,
        () -> storage.upload(42, new AcademicItemImageUpload(new byte[] {1}, "image/png")));
    assertThrows(IllegalStateException.class, () -> storage.delete("image-id"));

    verify(cloudinary, never()).uploader();
  }

  /**
   * Crea una instancia de {@link CloudinaryImageStorageImpl} configurada con el mock de Cloudinary.
   *
   * @return instancia de almacenamiento lista para pruebas
   */
  private CloudinaryImageStorageImpl createStorage() {
    when(cloudinary.uploader()).thenReturn(uploader);
    return new CloudinaryImageStorageImpl(
        CONFIGURED_URL,
        configuredUrl -> {
          assertEquals(CONFIGURED_URL, configuredUrl);
          return cloudinary;
        });
  }
}
