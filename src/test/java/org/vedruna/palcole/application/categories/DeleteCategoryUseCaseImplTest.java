package org.vedruna.palcole.application.categories;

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
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Tests unitarios de {@link DeleteCategoryUseCaseImpl}.
 *
 * <p>Cubren el borrado de categorías en la capa de aplicación, usando un mock del puerto de salida
 * {@link CategoryStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteCategoryUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de categorías. */
  @Mock private CategoryStorage categoryStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteCategoryUseCaseImpl deleteCategoryUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el id existe.
   *
   * <p>Entrada: id 1. El mock no lanza error y se comprueba que se invoca una única vez.
   */
  @Test
  @DisplayName("Test caso de uso deleteCategory Ok")
  void deleteCategoryOkTest() {

    // INPUT
    Integer categoryIdInput = 1;

    // MOCKS
    doNothing().when(categoryStorage).deleteCategory(categoryIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(() -> deleteCategoryUseCaseImpl.deleteCategory(categoryIdInput));
    verify(categoryStorage).deleteCategory(categoryIdInput);
  }

  /**
   * Verifica el caso de error cuando la categoría a borrar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link CategoryNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra la categoría con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso deleteCategory Ko")
  void deleteCategoryKoTest() {

    // INPUT
    Integer categoryIdInput = 99;

    // MOCKS
    doThrow(new CategoryNotFoundException(99))
        .when(categoryStorage)
        .deleteCategory(categoryIdInput);

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> deleteCategoryUseCaseImpl.deleteCategory(categoryIdInput));

    assertEquals("No se encuentra la categoría con id: 99", ex.getMessage());
  }
}
