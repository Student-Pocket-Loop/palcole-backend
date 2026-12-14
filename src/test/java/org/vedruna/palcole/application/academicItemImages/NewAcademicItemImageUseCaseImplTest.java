package org.vedruna.palcole.application.academicItemImages;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/** Prueba unitaria de {@link NewAcademicItemImageUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class NewAcademicItemImageUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private AcademicItemImageStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private NewAcademicItemImageUseCaseImpl useCase;

  /** Comprueba que se delega la subida de varias imágenes sin modificar el orden de entrada. */
  @Test
  void delegatesToStorage() {
    List<AcademicItemImageUpload> uploads =
        List.of(
            new AcademicItemImageUpload(new byte[] {1}, "image/png"),
            new AcademicItemImageUpload(new byte[] {2}, "image/jpeg"));
    List<AcademicItemImage> expected = List.of(new AcademicItemImage(), new AcademicItemImage());
    when(storage.insertImages(3, uploads)).thenReturn(expected);

    assertSame(expected, useCase.newImages(3, uploads));
  }
}
