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
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/** Prueba unitaria de {@link SelectAllAcademicItemImagesUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class SelectAllAcademicItemImagesUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private AcademicItemImageStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private SelectAllAcademicItemImagesUseCaseImpl useCase;

  /** Comprueba que se delega el listado de imágenes asociadas a un artículo. */
  @Test
  void delegatesToStorage() {
    List<AcademicItemImage> expected = List.of(new AcademicItemImage());
    when(storage.selectAllByItemId(3)).thenReturn(expected);

    assertSame(expected, useCase.selectAllByItemId(3));
  }
}
