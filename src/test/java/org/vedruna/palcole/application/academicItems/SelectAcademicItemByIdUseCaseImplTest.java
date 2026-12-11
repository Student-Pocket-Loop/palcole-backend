package org.vedruna.palcole.application.academicItems;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Tests unitarios de {@link SelectAcademicItemByIdUseCaseImpl}.
 *
 * <p>Cubren la consulta de un artículo académico por identificador en la capa de aplicación, usando
 * un mock del puerto de salida {@link AcademicItemStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectAcademicItemByIdUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de artículos académicos. */
  @Mock private AcademicItemStorage academicItemStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectAcademicItemByIdUseCaseImpl selectAcademicItemByIdUseCaseImpl;

  /**
   * Crea un artículo académico de prueba con los valores indicados.
   *
   * @param itemId identificador del artículo
   * @param title título del artículo
   * @return artículo con estudiante y categoría 1, precio 10.00 y estado disponible
   */
  private AcademicItem crearAcademicItem(Integer itemId, String title) {
    AcademicItem o = new AcademicItem();
    o.setItemId(itemId);
    o.setStudentId(1);
    o.setCategoryId(1);
    o.setTitle(title);
    o.setDescription("En buen estado");
    o.setPrice(new BigDecimal("10.00"));
    o.setItemCondition(ItemCondition.USADO);
    o.setListingType(ListingType.VENTA);
    o.setSaleStatus(SaleStatus.DISPONIBLE);
    o.setPublishedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Verifica que se devuelve el artículo existente cuando el id es válido.
   *
   * <p>Entrada: id 1. El mock devuelve el artículo "Calculadora"; se comprueba que el resultado no
   * es nulo y coincide con el almacenado.
   */
  @Test
  @DisplayName("Test caso de uso selectAcademicItemById Ok")
  void selectAcademicItemByIdOkTest() {

    // INPUT
    Integer itemIdInput = 1;

    // ESPERADO
    AcademicItem academicItemEsperado = crearAcademicItem(1, "Calculadora");

    // MOCKS
    when(academicItemStorage.findAcademicItemById(itemIdInput)).thenReturn(academicItemEsperado);

    // EJECUCIÓN
    AcademicItem res = selectAcademicItemByIdUseCaseImpl.selectAcademicItemById(itemIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(academicItemEsperado, res);
        });
    verify(academicItemStorage).findAcademicItemById(itemIdInput);
  }

  /**
   * Verifica el caso de error cuando el artículo no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link AcademicItemNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra el artículo con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso selectAcademicItemById Ko")
  void selectAcademicItemByIdKoTest() {

    // INPUT
    Integer itemIdInput = 99;

    // MOCKS
    when(academicItemStorage.findAcademicItemById(itemIdInput))
        .thenThrow(new AcademicItemNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> selectAcademicItemByIdUseCaseImpl.selectAcademicItemById(itemIdInput));

    assertEquals("No se encuentra el artículo con id: 99", ex.getMessage());
  }
}
