package org.vedruna.palcole.application.academicItemImages;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/** Prueba unitaria de {@link SelectAcademicItemImageByIdUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class SelectAcademicItemImageByIdUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private AcademicItemImageStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private SelectAcademicItemImageByIdUseCaseImpl useCase;

  /** Comprueba que se delega la consulta de una imagen por artículo e identificador. */
  @Test
  void delegatesToStorage() {
    AcademicItemImage expected = new AcademicItemImage();
    when(storage.findById(3, 5)).thenReturn(expected);

    assertSame(expected, useCase.selectById(3, 5));
  }
}
