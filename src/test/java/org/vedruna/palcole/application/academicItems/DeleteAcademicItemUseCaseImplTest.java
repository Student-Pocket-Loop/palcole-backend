package org.vedruna.palcole.application.academicItems;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Tests unitarios de {@link DeleteAcademicItemUseCaseImpl}.
 *
 * <p>Cubren el borrado de artículos académicos en la capa de aplicación, usando un mock del puerto
 * de salida {@link AcademicItemStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteAcademicItemUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de artículos académicos. */
  @Mock private AcademicItemStorage academicItemStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteAcademicItemUseCaseImpl deleteAcademicItemUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el id existe.
   *
   * <p>Entrada: id 1. El mock no lanza error y se comprueba que se invoca una única vez.
   */
  @Test
  @DisplayName("Test caso de uso deleteAcademicItem Ok")
  void deleteAcademicItemOkTest() {

    // INPUT
    Integer itemIdInput = 1;

    // MOCKS
    doNothing().when(academicItemStorage).deleteAcademicItem(itemIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(() -> deleteAcademicItemUseCaseImpl.deleteAcademicItem(itemIdInput));
    verify(academicItemStorage).deleteAcademicItem(itemIdInput);
  }

  /**
   * Verifica el caso de error cuando el artículo a borrar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link AcademicItemNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra el artículo con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso deleteAcademicItem Ko")
  void deleteAcademicItemKoTest() {

    // INPUT
    Integer itemIdInput = 99;

    // MOCKS
    doThrow(new AcademicItemNotFoundException(99))
        .when(academicItemStorage)
        .deleteAcademicItem(itemIdInput);

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> deleteAcademicItemUseCaseImpl.deleteAcademicItem(itemIdInput));

    assertEquals("No se encuentra el artículo con id: 99", ex.getMessage());
  }
}
