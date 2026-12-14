package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionAlreadyExistsException;
import org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionNotFoundException;
import org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException;
import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.FavoritePromotionOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.FavoritePromotionId;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoritePromotionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.FavoritePromotionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.PromotionRepository;

/**
 * Tests unitarios de {@link FavoritePromotionStorageImpl}, adaptador de favoritos de promociones.
 *
 * <p>Se simulan {@link FavoritePromotionRepository} y {@link FavoritePromotionOutConverter} para
 * validar la paginación, la clave {@link FavoritePromotionId} y las reglas de duplicado y ausencia.
 */
@ExtendWith(MockitoExtension.class)
class FavoritePromotionStorageImplTest {

  @Mock private FavoritePromotionRepository favoritePromotionRepository;

  /** Dependencia simulada para probar la edición. */
  @Mock private PromotionRepository promotionRepository;

  @Mock private FavoritePromotionOutConverter favoritePromotionOutConverter;

  @InjectMocks private FavoritePromotionStorageImpl favoritePromotionStorageImpl;

  /**
   * Crea un favorito de promoción de dominio con la clave usuario-promoción indicada.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción
   * @return favorito de dominio para las pruebas
   */
  private FavoritePromotion crearFavoritePromotion(Integer userId, Integer promotionId) {
    FavoritePromotion o = new FavoritePromotion();
    o.setUserId(userId);
    o.setPromotionId(promotionId);
    return o;
  }

  /**
   * Crea una entidad de favorito de promoción con la clave usuario-promoción indicada.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción
   * @return entidad de favorito para las pruebas
   */
  private FavoritePromotionEntity crearFavoritePromotionEntity(
      Integer userId, Integer promotionId) {
    FavoritePromotionEntity o = new FavoritePromotionEntity();
    o.setUserId(userId);
    o.setPromotionId(promotionId);
    return o;
  }

  /**
   * Comprueba que {@code selectAllFavoritePromotions} devuelve la página convertida al dominio.
   *
   * <p>Entrada: paginación {@code (0, 10, "UNSORTED")}. Resultado esperado: {@link PageModel} con
   * los dos favoritos simulados y sus metadatos de paginación.
   */
  @Test
  @DisplayName("Test storage selectAllFavoritePromotions Ok")
  void selectAllFavoritePromotionsOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    PageModel<FavoritePromotion> pageModelEsperado =
        new PageModel<>(
            List.of(crearFavoritePromotion(1, 10), crearFavoritePromotion(2, 20)), 2, 1, 2, 10, 0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<FavoritePromotionEntity> pageEntityMock =
        new PageImpl<>(
            List.of(crearFavoritePromotionEntity(1, 10), crearFavoritePromotionEntity(2, 20)),
            pageableMock,
            2);
    PageModel<FavoritePromotion> pageModelMock =
        new PageModel<>(
            List.of(crearFavoritePromotion(1, 10), crearFavoritePromotion(2, 20)), 2, 1, 2, 10, 0);

    when(favoritePromotionOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(favoritePromotionRepository.findAll(pageableMock)).thenReturn(pageEntityMock);
    when(favoritePromotionOutConverter.toFavoritePromotionPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<FavoritePromotion> res =
        favoritePromotionStorageImpl.selectAllFavoritePromotions(pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(pageModelEsperado, res);
        });
  }

  /**
   * Verifica que un orden inválido se propaga sin convertir la página.
   *
   * <p>Entrada: paginación con {@code "INVALID_SORT"}; el repositorio lanza {@link
   * IllegalArgumentException}. Resultado esperado: la excepción con el mensaje {@code "Propiedad de
   * ordenación inválida"} y sin llamada a {@code toFavoritePromotionPageModel}.
   */
  @Test
  @DisplayName("Test storage selectAllFavoritePromotions Ko")
  void selectAllFavoritePromotionsKoTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "INVALID_SORT");

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);

    when(favoritePromotionOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(favoritePromotionRepository.findAll(pageableMock))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> favoritePromotionStorageImpl.selectAllFavoritePromotions(pageableModelInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
    verify(favoritePromotionOutConverter, never()).toFavoritePromotionPageModel(any());
  }

  /**
   * Comprueba que {@code findFavoritePromotionById} localiza el favorito por su clave compuesta.
   *
   * <p>Entrada: usuario {@code 1} y promoción {@code 10}. Resultado esperado: favorito de dominio
   * con esos identificadores.
   */
  @Test
  @DisplayName("Test storage findFavoritePromotionById Ok")
  void findFavoritePromotionByIdOkTest() {

    // INPUT
    Integer userIdInput = 1;
    Integer promotionIdInput = 10;

    // ESPERADO
    FavoritePromotion favoritePromotionEsperado = crearFavoritePromotion(1, 10);

    // MOCKS
    FavoritePromotionEntity favoritePromotionEntityMock = crearFavoritePromotionEntity(1, 10);
    FavoritePromotion favoritePromotionMock = crearFavoritePromotion(1, 10);

    when(favoritePromotionRepository.findById(
            new FavoritePromotionId(userIdInput, promotionIdInput)))
        .thenReturn(Optional.of(favoritePromotionEntityMock));
    when(favoritePromotionOutConverter.toDomain(favoritePromotionEntityMock))
        .thenReturn(favoritePromotionMock);

    // EJECUCIÓN
    FavoritePromotion res =
        favoritePromotionStorageImpl.findFavoritePromotionById(userIdInput, promotionIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoritePromotionEsperado, res);
        });
  }

  /**
   * Verifica el error al buscar un favorito de promoción inexistente.
   *
   * <p>Entrada: usuario {@code 99} y promoción {@code 98}. Resultado esperado: {@link
   * FavoritePromotionNotFoundException} con el mensaje que incluye ambos identificadores y sin
   * conversión.
   */
  @Test
  @DisplayName("Test storage findFavoritePromotionById Ko")
  void findFavoritePromotionByIdKoTest() {

    // INPUT
    Integer userIdInput = 99;
    Integer promotionIdInput = 98;

    // MOCKS
    when(favoritePromotionRepository.findById(
            new FavoritePromotionId(userIdInput, promotionIdInput)))
        .thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    FavoritePromotionNotFoundException ex =
        assertThrows(
            FavoritePromotionNotFoundException.class,
            () ->
                favoritePromotionStorageImpl.findFavoritePromotionById(
                    userIdInput, promotionIdInput));

    assertEquals(
        "No se encuentra el favorito de promoción con userId: 99 e promotionId: 98",
        ex.getMessage());
    verify(favoritePromotionOutConverter, never()).toDomain(any(FavoritePromotionEntity.class));
  }

  /**
   * Comprueba que {@code insertFavoritePromotion} crea el favorito cuando no existe.
   *
   * <p>Entrada: favorito usuario {@code 1}, promoción {@code 10}. Resultado esperado: el favorito
   * convertido de dominio tras persistirlo.
   */
  @Test
  @DisplayName("Test storage insertFavoritePromotion Ok")
  void insertFavoritePromotionOkTest() {

    // INPUT
    FavoritePromotion newFavoritePromotionInput = crearFavoritePromotion(1, 10);

    // ESPERADO
    FavoritePromotion favoritePromotionEsperado = crearFavoritePromotion(1, 10);

    // MOCKS
    FavoritePromotionEntity favoritePromotionEntityNuevoMock = crearFavoritePromotionEntity(1, 10);
    FavoritePromotionEntity favoritePromotionEntityGuardadoMock =
        crearFavoritePromotionEntity(1, 10);
    FavoritePromotion favoritePromotionCreadoMock = crearFavoritePromotion(1, 10);

    when(favoritePromotionRepository.existsById(new FavoritePromotionId(1, 10))).thenReturn(false);
    when(favoritePromotionOutConverter.toEntity(newFavoritePromotionInput))
        .thenReturn(favoritePromotionEntityNuevoMock);
    when(favoritePromotionRepository.save(favoritePromotionEntityNuevoMock))
        .thenReturn(favoritePromotionEntityGuardadoMock);
    when(favoritePromotionOutConverter.toDomain(favoritePromotionEntityGuardadoMock))
        .thenReturn(favoritePromotionCreadoMock);

    // EJECUCIÓN
    FavoritePromotion res =
        favoritePromotionStorageImpl.insertFavoritePromotion(newFavoritePromotionInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoritePromotionEsperado, res);
        });
  }

  /**
   * Verifica que no se duplica un favorito de promoción ya existente.
   *
   * <p>Entrada: favorito usuario {@code 1}, promoción {@code 10} ya presente. Resultado esperado:
   * {@link FavoritePromotionAlreadyExistsException} cuyo mensaje empieza por {@code "Ya existe el
   * favorito de promoción"}; no se guarda ni se convierte.
   */
  @Test
  @DisplayName("Test storage insertFavoritePromotion Ko")
  void insertFavoritePromotionKoTest() {

    // INPUT
    FavoritePromotion newFavoritePromotionInput = crearFavoritePromotion(1, 10);

    // MOCKS
    when(favoritePromotionRepository.existsById(new FavoritePromotionId(1, 10))).thenReturn(true);

    // EJECUCIÓN Y VALIDACIONES
    FavoritePromotionAlreadyExistsException ex =
        assertThrows(
            FavoritePromotionAlreadyExistsException.class,
            () -> favoritePromotionStorageImpl.insertFavoritePromotion(newFavoritePromotionInput));

    assertTrue(ex.getMessage().startsWith("Ya existe el favorito de promoción"));
    verify(favoritePromotionRepository, never()).save(any(FavoritePromotionEntity.class));
    verify(favoritePromotionOutConverter, never()).toDomain(any(FavoritePromotionEntity.class));
  }

  /**
   * Comprueba que {@code deleteFavoritePromotion} elimina el favorito existente.
   *
   * <p>Entrada: usuario {@code 1}, promoción {@code 10}. Resultado esperado: se verifican {@code
   * existsById} y {@code deleteById} con la clave compuesta.
   */
  @Test
  @DisplayName("Test storage deleteFavoritePromotion Ok")
  void deleteFavoritePromotionOkTest() {

    // INPUT
    Integer userIdInput = 1;
    Integer promotionIdInput = 10;

    // MOCKS
    when(favoritePromotionRepository.existsById(
            new FavoritePromotionId(userIdInput, promotionIdInput)))
        .thenReturn(true);
    doNothing()
        .when(favoritePromotionRepository)
        .deleteById(new FavoritePromotionId(userIdInput, promotionIdInput));

    // EJECUCIÓN
    favoritePromotionStorageImpl.deleteFavoritePromotion(userIdInput, promotionIdInput);

    // VALIDACIONES
    verify(favoritePromotionRepository)
        .existsById(new FavoritePromotionId(userIdInput, promotionIdInput));
    verify(favoritePromotionRepository)
        .deleteById(new FavoritePromotionId(userIdInput, promotionIdInput));
  }

  /**
   * Verifica que eliminar un favorito de promoción inexistente lanza la excepción de dominio.
   *
   * <p>Entrada: usuario {@code 99}, promoción {@code 98}. Resultado esperado: {@link
   * FavoritePromotionNotFoundException} con ambos identificadores en el mensaje y sin borrado.
   */
  @Test
  @DisplayName("Test storage deleteFavoritePromotion Ko")
  void deleteFavoritePromotionKoTest() {

    // INPUT
    Integer userIdInput = 99;
    Integer promotionIdInput = 98;

    // MOCKS
    when(favoritePromotionRepository.existsById(
            new FavoritePromotionId(userIdInput, promotionIdInput)))
        .thenReturn(false);

    // EJECUCIÓN Y VALIDACIONES
    FavoritePromotionNotFoundException ex =
        assertThrows(
            FavoritePromotionNotFoundException.class,
            () ->
                favoritePromotionStorageImpl.deleteFavoritePromotion(
                    userIdInput, promotionIdInput));

    assertEquals(
        "No se encuentra el favorito de promoción con userId: 99 e promotionId: 98",
        ex.getMessage());
    verify(favoritePromotionRepository, never()).deleteById(any());
  }

  /** Comprueba que la edición devuelve el favorito con la nueva clave de usuario y promoción. */
  @Test
  void updateFavoriteReturnsTheFavoriteWithItsNewTarget() {
    FavoritePromotionEntity updated = crearFavoritePromotionEntity(2, 4);
    FavoritePromotion expected = crearFavoritePromotion(2, 4);
    when(promotionRepository.existsById(4)).thenReturn(true);
    when(favoritePromotionRepository.replaceTarget(2, 3, 4)).thenReturn(1);
    when(favoritePromotionRepository.findById(new FavoritePromotionId(2, 4)))
        .thenReturn(Optional.of(updated));
    when(favoritePromotionOutConverter.toDomain(updated)).thenReturn(expected);

    assertEquals(expected, favoritePromotionStorageImpl.updateFavoritePromotion(2, 3, 4));
  }

  /** Comprueba que la edición se rechaza si la promoción de destino no existe. */
  @Test
  void updateFavoriteRejectsAMissingTarget() {
    assertThrows(
        PromotionNotFoundException.class,
        () -> favoritePromotionStorageImpl.updateFavoritePromotion(2, 3, 4));
    verify(favoritePromotionRepository, never()).replaceTarget(2, 3, 4);
  }

  /** Comprueba que la edición se rechaza si no existe el favorito original. */
  @Test
  void updateFavoriteRejectsAMissingFavorite() {
    when(promotionRepository.existsById(4)).thenReturn(true);

    assertThrows(
        FavoritePromotionNotFoundException.class,
        () -> favoritePromotionStorageImpl.updateFavoritePromotion(2, 3, 4));
  }
}
