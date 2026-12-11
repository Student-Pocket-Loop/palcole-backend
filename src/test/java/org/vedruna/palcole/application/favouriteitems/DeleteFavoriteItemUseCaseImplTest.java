package org.vedruna.palcole.application.favouriteitems;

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
import org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/**
 * Tests unitarios de {@link DeleteFavoriteItemUseCaseImpl}.
 *
 * <p>Cubren el borrado de artículos favoritos en la capa de aplicación, usando un mock del puerto
 * de salida {@link FavoriteItemStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteFavoriteItemUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de artículos favoritos. */
  @Mock private FavoriteItemStorage favoriteItemStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteFavoriteItemUseCaseImpl deleteFavoriteItemUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el favorito existe.
   *
   * <p>Entrada: usuario 1 y artículo 10. El mock no lanza error y se comprueba que se invoca una
   * única vez con la clave indicada.
   */
  @Test
  @DisplayName("Test caso de uso deleteFavoriteItem Ok")
  void deleteFavoriteItemOkTest() {

    // INPUT
    Integer userIdInput = 1;
    Integer itemIdInput = 10;

    // MOCKS
    doNothing().when(favoriteItemStorage).deleteFavoriteItem(userIdInput, itemIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(
        () -> deleteFavoriteItemUseCaseImpl.deleteFavoriteItem(userIdInput, itemIdInput));
    verify(favoriteItemStorage).deleteFavoriteItem(userIdInput, itemIdInput);
  }

  /**
   * Verifica el caso de error cuando el favorito a borrar no existe.
   *
   * <p>Entrada: usuario 99 y artículo 98. El mock lanza {@link FavoriteItemNotFoundException} y se
   * comprueba el mensaje "No se encuentra el favorito de artículo con userId: 99 e itemId: 98".
   */
  @Test
  @DisplayName("Test caso de uso deleteFavoriteItem Ko")
  void deleteFavoriteItemKoTest() {

    // INPUT
    Integer userIdInput = 99;
    Integer itemIdInput = 98;

    // MOCKS
    doThrow(new FavoriteItemNotFoundException(99, 98))
        .when(favoriteItemStorage)
        .deleteFavoriteItem(userIdInput, itemIdInput);

    // EJECUCIÓN Y VALIDACIONES
    FavoriteItemNotFoundException ex =
        assertThrows(
            FavoriteItemNotFoundException.class,
            () -> deleteFavoriteItemUseCaseImpl.deleteFavoriteItem(userIdInput, itemIdInput));

    assertEquals(
        "No se encuentra el favorito de artículo con userId: 99 e itemId: 98", ex.getMessage());
  }
}
