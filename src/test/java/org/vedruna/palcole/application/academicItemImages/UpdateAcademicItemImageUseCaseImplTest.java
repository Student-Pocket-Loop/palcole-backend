package org.vedruna.palcole.application.academicItemImages;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/** Prueba unitaria de {@link UpdateAcademicItemImageUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class UpdateAcademicItemImageUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private AcademicItemImageStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private UpdateAcademicItemImageUseCaseImpl useCase;

  /** Comprueba que se delega el reemplazo de una imagen concreta de un artículo. */
  @Test
  void delegatesToStorage() {
    AcademicItemImageUpload upload = new AcademicItemImageUpload(new byte[] {1}, "image/png");
    AcademicItemImage expected = new AcademicItemImage();
    when(storage.updateImage(3, 5, upload)).thenReturn(expected);

    assertSame(expected, useCase.updateImage(3, 5, upload));
  }
}
