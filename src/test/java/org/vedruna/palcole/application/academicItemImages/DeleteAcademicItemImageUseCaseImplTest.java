package org.vedruna.palcole.application.academicItemImages;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

/** Prueba unitaria de {@link DeleteAcademicItemImageUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class DeleteAcademicItemImageUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private AcademicItemImageStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private DeleteAcademicItemImageUseCaseImpl useCase;

  /** Comprueba que se delega el borrado de la imagen solicitada. */
  @Test
  void delegatesToStorage() {
    useCase.deleteImage(3, 5);

    verify(storage).deleteImage(3, 5);
  }
}
