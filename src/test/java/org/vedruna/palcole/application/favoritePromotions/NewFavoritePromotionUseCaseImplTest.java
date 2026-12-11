package org.vedruna.palcole.application.favoritePromotions;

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
import org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionAlreadyExistsException;
import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/**
 * Tests unitarios de {@link NewFavoritePromotionUseCaseImpl}.
 *
 * <p>Cubren el alta de promociones favoritas en la capa de aplicación, usando un mock del puerto de
 * salida {@link FavoritePromotionStorage}.
 */
@ExtendWith(MockitoExtension.class)
class NewFavoritePromotionUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de promociones favoritas. */
  @Mock private FavoritePromotionStorage favoritePromotionStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private NewFavoritePromotionUseCaseImpl newFavoritePromotionUseCaseImpl;

  /**
   * Crea una promoción favorita de prueba.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción
   * @return favorito con la clave compuesta indicada
   */
  private FavoritePromotion crearFavoritePromotion(Integer userId, Integer promotionId) {
    FavoritePromotion o = new FavoritePromotion();
    o.setUserId(userId);
    o.setPromotionId(promotionId);
    return o;
  }

  /**
   * Verifica que el favorito se crea correctamente.
   *
   * <p>Entrada: favorito del usuario 1 para la promoción 10. El mock devuelve el favorito
   * persistido y se comprueba que el resultado no es nulo y coincide con el esperado.
   */
  @Test
  @DisplayName("Test caso de uso newFavoritePromotion Ok")
  void newFavoritePromotionOkTest() {

    // INPUT
    FavoritePromotion newFavoritePromotionInput = crearFavoritePromotion(1, 10);

    // ESPERADO
    FavoritePromotion favoritePromotionEsperado = crearFavoritePromotion(1, 10);

    // MOCKS
    FavoritePromotion favoritePromotionCreadoMock = crearFavoritePromotion(1, 10);

    when(favoritePromotionStorage.insertFavoritePromotion(newFavoritePromotionInput))
        .thenReturn(favoritePromotionCreadoMock);

    // EJECUCIÓN
    FavoritePromotion res =
        newFavoritePromotionUseCaseImpl.newFavoritePromotion(newFavoritePromotionInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoritePromotionEsperado, res);
        });
    verify(favoritePromotionStorage).insertFavoritePromotion(newFavoritePromotionInput);
  }

  /**
   * Verifica el caso de error cuando el favorito ya existe.
   *
   * <p>Entrada: favorito del usuario 1 para la promoción 10. El mock lanza {@link
   * FavoritePromotionAlreadyExistsException}, que se propaga con mensaje no nulo.
   */
  @Test
  @DisplayName("Test caso de uso newFavoritePromotion Ko")
  void newFavoritePromotionKoTest() {

    // INPUT
    FavoritePromotion newFavoritePromotionInput = crearFavoritePromotion(1, 10);

    // MOCKS
    when(favoritePromotionStorage.insertFavoritePromotion(newFavoritePromotionInput))
        .thenThrow(new FavoritePromotionAlreadyExistsException(1, 10));

    // EJECUCIÓN Y VALIDACIONES
    FavoritePromotionAlreadyExistsException ex =
        assertThrows(
            FavoritePromotionAlreadyExistsException.class,
            () -> newFavoritePromotionUseCaseImpl.newFavoritePromotion(newFavoritePromotionInput));

    assertNotNull(ex.getMessage());
    verify(favoritePromotionStorage).insertFavoritePromotion(newFavoritePromotionInput);
  }
}
