package org.vedruna.palcole.application.promotions;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Tests unitarios de {@link SelectPromotionByIdUseCaseImpl}.
 *
 * <p>Cubren la consulta de una promoción por identificador en la capa de aplicación, usando un mock
 * del puerto de salida {@link PromotionStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectPromotionByIdUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de promociones. */
  @Mock private PromotionStorage promotionStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectPromotionByIdUseCaseImpl selectPromotionByIdUseCaseImpl;

  /**
   * Crea una promoción de prueba con los valores indicados.
   *
   * @param promotionId identificador de la promoción
   * @param title título de la promoción
   * @return promoción con precio original 20.00, descuento del 25 % y código VUELTA25
   */
  private Promotion crearPromotion(Integer promotionId, String title) {
    Promotion o = new Promotion();
    o.setPromotionId(promotionId);
    o.setCategoryId(1);
    o.setTitle(title);
    o.setDescription("Descuento por la vuelta al cole");
    o.setOriginalPrice(new BigDecimal("20.00"));
    o.setDiscountPrice(new BigDecimal("15.00"));
    o.setDiscountPercentage(25);
    o.setPromoCode("VUELTA25");
    o.setStartDate(LocalDate.of(2026, 9, 1));
    o.setEndDate(LocalDate.of(2026, 9, 30));
    return o;
  }

  /**
   * Verifica que se devuelve la promoción existente cuando el id es válido.
   *
   * <p>Entrada: id 1. El mock devuelve la promoción "Papelería"; se comprueba que el resultado no
   * es nulo y coincide con la almacenada.
   */
  @Test
  @DisplayName("Test caso de uso selectPromotionById Ok")
  void selectPromotionByIdOkTest() {

    // INPUT
    Integer promotionIdInput = 1;

    // ESPERADO
    Promotion promotionEsperado = crearPromotion(1, "Papelería");

    // MOCKS
    when(promotionStorage.findPromotionById(promotionIdInput)).thenReturn(promotionEsperado);

    // EJECUCIÓN
    Promotion res = selectPromotionByIdUseCaseImpl.selectPromotionById(promotionIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(promotionEsperado, res);
        });
    verify(promotionStorage).findPromotionById(promotionIdInput);
  }

  /**
   * Verifica el caso de error cuando la promoción no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link PromotionNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra la promoción con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso selectPromotionById Ko")
  void selectPromotionByIdKoTest() {

    // INPUT
    Integer promotionIdInput = 99;

    // MOCKS
    when(promotionStorage.findPromotionById(promotionIdInput))
        .thenThrow(new PromotionNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    PromotionNotFoundException ex =
        assertThrows(
            PromotionNotFoundException.class,
            () -> selectPromotionByIdUseCaseImpl.selectPromotionById(promotionIdInput));

    assertEquals("No se encuentra la promoción con id: 99", ex.getMessage());
  }
}
