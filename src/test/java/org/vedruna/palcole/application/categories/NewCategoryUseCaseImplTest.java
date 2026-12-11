package org.vedruna.palcole.application.categories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Tests unitarios de {@link NewCategoryUseCaseImpl}.
 *
 * <p>Cubren la creación de categorías en la capa de aplicación, usando un mock del puerto de salida
 * {@link CategoryStorage}.
 */
@ExtendWith(MockitoExtension.class)
class NewCategoryUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de categorías. */
  @Mock private CategoryStorage categoryStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private NewCategoryUseCaseImpl newCategoryUseCaseImpl;

  /**
   * Crea una categoría de prueba con los valores indicados.
   *
   * @param categoryId identificador de la categoría (nulo si aún no está persistida)
   * @param name nombre de la categoría
   * @return categoría con los datos proporcionados
   */
  private Category crearCategory(Integer categoryId, String name) {
    Category o = new Category();
    o.setCategoryId(categoryId);
    o.setName(name);
    return o;
  }

  /**
   * Verifica que la categoría se crea correctamente.
   *
   * <p>Entrada: categoría sin id "Libros". El mock devuelve la categoría persistida con id 3; se
   * comprueba que el resultado no es nulo y coincide con la esperada.
   */
  @Test
  @DisplayName("Test caso de uso newCategory Ok")
  void newCategoryOkTest() {

    // INPUT
    Category newCategoryInput = crearCategory(null, "Libros");

    // ESPERADO
    Category categoryEsperado = crearCategory(3, "Libros");

    // MOCKS
    Category categoryCreadoMock = crearCategory(3, "Libros");

    when(categoryStorage.insertCategory(newCategoryInput)).thenReturn(categoryCreadoMock);

    // EJECUCIÓN
    Category res = newCategoryUseCaseImpl.newCategory(newCategoryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(categoryEsperado, res);
        });
    verify(categoryStorage).insertCategory(newCategoryInput);
  }

  /**
   * Verifica el caso de error por conflicto de integridad al insertar.
   *
   * <p>Entrada: categoría sin id "Libros". El mock lanza {@link DataIntegrityViolationException}
   * con el mensaje "Conflicto con los datos existentes", que se propaga y se verifica como no nulo.
   */
  @Test
  @DisplayName("Test caso de uso newCategory Ko")
  void newCategoryKoTest() {

    // INPUT
    Category newCategoryInput = crearCategory(null, "Libros");

    // MOCKS
    when(categoryStorage.insertCategory(newCategoryInput))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> newCategoryUseCaseImpl.newCategory(newCategoryInput));

    assertNotNull(ex.getMessage());
    verify(categoryStorage).insertCategory(newCategoryInput);
  }
}
