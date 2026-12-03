package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

class AcademicItemImageUploadConverterTest {

  private final AcademicItemImageUploadConverter converter = new AcademicItemImageUploadConverter();

  @Test
  void convertsMultipartFileBytesAndContentType() {
    byte[] content = new byte[] {1, 2, 3};
    MockMultipartFile file = new MockMultipartFile("image", "book.png", "image/png", content);

    AcademicItemImageUpload upload = converter.toUpload(file);

    assertArrayEquals(content, upload.getContent());
    assertEquals("image/png", upload.getContentType());
  }

  @Test
  void wrapsFailureReadingMultipartFile() throws IOException {
    MultipartFile file = mock(MultipartFile.class);
    IOException readFailure = new IOException("read failed");
    when(file.getBytes()).thenThrow(readFailure);

    IllegalStateException exception =
        assertThrows(IllegalStateException.class, () -> converter.toUpload(file));

    assertEquals("No se pudo leer el archivo de imagen", exception.getMessage());
    assertSame(readFailure, exception.getCause());
  }
}
