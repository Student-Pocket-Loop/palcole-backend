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
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemAlreadyExistsException;
import org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemNotFoundException;
import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.FavoriteItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemId;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.FavoriteItemRepository;

/**
 * Tests unitarios de {@link FavoriteItemStorageImpl}, adaptador de favoritos de artículos.
 *
 * <p>Se simulan {@link FavoriteItemRepository} y {@link FavoriteItemOutConverter} para cubrir la
 * paginación, la clave compuesta {@link FavoriteItemId} y las reglas de duplicado y ausencia.
 */
@ExtendWith(MockitoExtension.class)
class FavoriteItemStorageImplTest {

  @Mock private FavoriteItemRepository favoriteItemRepository;

  /** Dependencia simulada para probar la edición. */
  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private FavoriteItemOutConverter favoriteItemOutConverter;

  @InjectMocks private FavoriteItemStorageImpl favoriteItemStorageImpl;

  /**
   * Crea un favorito de artículo de dominio con la clave usuario-artículo indicada.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return favorito de dominio para las pruebas
   */
  private FavoriteItem crearFavoriteItem(Integer userId, Integer itemId) {
    FavoriteItem o = new FavoriteItem();
    o.setUserId(userId);
    o.setItemId(itemId);
    return o;
  }

  /**
   * Crea una entidad de favorito de artículo con la clave usuario-artículo indicada.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return entidad de favorito para las pruebas
   */
  private FavoriteItemEntity crearFavoriteItemEntity(Integer userId, Integer itemId) {
    FavoriteItemEntity o = new FavoriteItemEntity();
    o.setUserId(userId);
    o.setItemId(itemId);
    return o;
  }

  /**
   * Comprueba que {@code selectAllFavoriteItems} devuelve la página de favoritos convertida.
   *
   * <p>Entrada: paginación {@code (0, 10, "UNSORTED")}. Resultado esperado: {@link PageModel} con
   * los dos favoritos simulados y sus metadatos de paginación.
   */
  @Test
  @DisplayName("Test storage selectAllFavoriteItems Ok")
  void selectAllFavoriteItemsOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    PageModel<FavoriteItem> pageModelEsperado =
        new PageModel<>(
            List.of(crearFavoriteItem(1, 10), crearFavoriteItem(2, 20)), 2, 1, 2, 10, 0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<FavoriteItemEntity> pageEntityMock =
        new PageImpl<>(
            List.of(crearFavoriteItemEntity(1, 10), crearFavoriteItemEntity(2, 20)),
            pageableMock,
            2);
    PageModel<FavoriteItem> pageModelMock =
        new PageModel<>(
            List.of(crearFavoriteItem(1, 10), crearFavoriteItem(2, 20)), 2, 1, 2, 10, 0);

    when(favoriteItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(favoriteItemRepository.findAll(pageableMock)).thenReturn(pageEntityMock);
    when(favoriteItemOutConverter.toFavoriteItemPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<FavoriteItem> res =
        favoriteItemStorageImpl.selectAllFavoriteItems(pageableModelInput);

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
   * ordenación inválida"} y sin llamada a {@code toFavoriteItemPageModel}.
   */
  @Test
  @DisplayName("Test storage selectAllFavoriteItems Ko")
  void selectAllFavoriteItemsKoTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "INVALID_SORT");

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);

    when(favoriteItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(favoriteItemRepository.findAll(pageableMock))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> favoriteItemStorageImpl.selectAllFavoriteItems(pageableModelInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
    verify(favoriteItemOutConverter, never()).toFavoriteItemPageModel(any());
  }

  /**
   * Comprueba que {@code findFavoriteItemById} localiza el favorito por su clave compuesta.
   *
   * <p>Entrada: usuario {@code 1} y artículo {@code 10}. Resultado esperado: favorito de dominio
   * con esos identificadores.
   */
  @Test
  @DisplayName("Test storage findFavoriteItemById Ok")
  void findFavoriteItemByIdOkTest() {

    // INPUT
    Integer userIdInput = 1;
    Integer itemIdInput = 10;

    // ESPERADO
    FavoriteItem favoriteItemEsperado = crearFavoriteItem(1, 10);

    // MOCKS
    FavoriteItemEntity favoriteItemEntityMock = crearFavoriteItemEntity(1, 10);
    FavoriteItem favoriteItemMock = crearFavoriteItem(1, 10);

    when(favoriteItemRepository.findById(new FavoriteItemId(userIdInput, itemIdInput)))
        .thenReturn(Optional.of(favoriteItemEntityMock));
    when(favoriteItemOutConverter.toDomain(favoriteItemEntityMock)).thenReturn(favoriteItemMock);

    // EJECUCIÓN
    FavoriteItem res = favoriteItemStorageImpl.findFavoriteItemById(userIdInput, itemIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoriteItemEsperado, res);
        });
  }

  /**
   * Verifica el error al buscar un favorito inexistente.
   *
   * <p>Entrada: usuario {@code 99} y artículo {@code 98}. Resultado esperado: {@link
   * FavoriteItemNotFoundException} con el mensaje que incluye ambos identificadores y sin
   * conversión.
   */
  @Test
  @DisplayName("Test storage findFavoriteItemById Ko")
  void findFavoriteItemByIdKoTest() {

    // INPUT
    Integer userIdInput = 99;
    Integer itemIdInput = 98;

    // MOCKS
    when(favoriteItemRepository.findById(new FavoriteItemId(userIdInput, itemIdInput)))
        .thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    FavoriteItemNotFoundException ex =
        assertThrows(
            FavoriteItemNotFoundException.class,
            () -> favoriteItemStorageImpl.findFavoriteItemById(userIdInput, itemIdInput));

    assertEquals(
        "No se encuentra el favorito de artículo con userId: 99 e itemId: 98", ex.getMessage());
    verify(favoriteItemOutConverter, never()).toDomain(any(FavoriteItemEntity.class));
  }

  /**
   * Comprueba que {@code insertFavoriteItem} crea el favorito cuando no existe previamente.
   *
   * <p>Entrada: favorito usuario {@code 1}, artículo {@code 10}. Resultado esperado: el favorito
   * convertido de dominio tras persistirlo.
   */
  @Test
  @DisplayName("Test storage insertFavoriteItem Ok")
  void insertFavoriteItemOkTest() {

    // INPUT
    FavoriteItem newFavoriteItemInput = crearFavoriteItem(1, 10);

    // ESPERADO
    FavoriteItem favoriteItemEsperado = crearFavoriteItem(1, 10);

    // MOCKS
    FavoriteItemEntity favoriteItemEntityNuevoMock = crearFavoriteItemEntity(1, 10);
    FavoriteItemEntity favoriteItemEntityGuardadoMock = crearFavoriteItemEntity(1, 10);
    FavoriteItem favoriteItemCreadoMock = crearFavoriteItem(1, 10);

    when(favoriteItemRepository.existsById(new FavoriteItemId(1, 10))).thenReturn(false);
    when(favoriteItemOutConverter.toEntity(newFavoriteItemInput))
        .thenReturn(favoriteItemEntityNuevoMock);
    when(favoriteItemRepository.save(favoriteItemEntityNuevoMock))
        .thenReturn(favoriteItemEntityGuardadoMock);
    when(favoriteItemOutConverter.toDomain(favoriteItemEntityGuardadoMock))
        .thenReturn(favoriteItemCreadoMock);

    // EJECUCIÓN
    FavoriteItem res = favoriteItemStorageImpl.insertFavoriteItem(newFavoriteItemInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoriteItemEsperado, res);
        });
  }

  /**
   * Verifica que no se duplica un favorito ya existente.
   *
   * <p>Entrada: favorito usuario {@code 1}, artículo {@code 10} ya presente. Resultado esperado:
   * {@link FavoriteItemAlreadyExistsException} cuyo mensaje empieza por {@code "Ya existe el
   * favorito de artículo"}; no se guarda ni se convierte.
   */
  @Test
  @DisplayName("Test storage insertFavoriteItem Ko")
  void insertFavoriteItemKoTest() {

    // INPUT
    FavoriteItem newFavoriteItemInput = crearFavoriteItem(1, 10);

    // MOCKS
    when(favoriteItemRepository.existsById(new FavoriteItemId(1, 10))).thenReturn(true);

    // EJECUCIÓN Y VALIDACIONES
    FavoriteItemAlreadyExistsException ex =
        assertThrows(
            FavoriteItemAlreadyExistsException.class,
            () -> favoriteItemStorageImpl.insertFavoriteItem(newFavoriteItemInput));

    assertTrue(ex.getMessage().startsWith("Ya existe el favorito de artículo"));
    verify(favoriteItemRepository, never()).save(any(FavoriteItemEntity.class));
    verify(favoriteItemOutConverter, never()).toDomain(any(FavoriteItemEntity.class));
  }

  /**
   * Comprueba que {@code deleteFavoriteItem} elimina el favorito existente.
   *
   * <p>Entrada: usuario {@code 1}, artículo {@code 10}. Resultado esperado: se verifican {@code
   * existsById} y {@code deleteById} con la clave compuesta.
   */
  @Test
  @DisplayName("Test storage deleteFavoriteItem Ok")
  void deleteFavoriteItemOkTest() {

    // INPUT
    Integer userIdInput = 1;
    Integer itemIdInput = 10;

    // MOCKS
    when(favoriteItemRepository.existsById(new FavoriteItemId(userIdInput, itemIdInput)))
        .thenReturn(true);
    doNothing()
        .when(favoriteItemRepository)
        .deleteById(new FavoriteItemId(userIdInput, itemIdInput));

    // EJECUCIÓN
    favoriteItemStorageImpl.deleteFavoriteItem(userIdInput, itemIdInput);

    // VALIDACIONES
    verify(favoriteItemRepository).existsById(new FavoriteItemId(userIdInput, itemIdInput));
    verify(favoriteItemRepository).deleteById(new FavoriteItemId(userIdInput, itemIdInput));
  }

  /**
   * Verifica que eliminar un favorito inexistente lanza la excepción de dominio.
   *
   * <p>Entrada: usuario {@code 99}, artículo {@code 98}. Resultado esperado: {@link
   * FavoriteItemNotFoundException} con ambos identificadores en el mensaje y sin borrado.
   */
  @Test
  @DisplayName("Test storage deleteFavoriteItem Ko")
  void deleteFavoriteItemKoTest() {

    // INPUT
    Integer userIdInput = 99;
    Integer itemIdInput = 98;

    // MOCKS
    when(favoriteItemRepository.existsById(new FavoriteItemId(userIdInput, itemIdInput)))
        .thenReturn(false);

    // EJECUCIÓN Y VALIDACIONES
    FavoriteItemNotFoundException ex =
        assertThrows(
            FavoriteItemNotFoundException.class,
            () -> favoriteItemStorageImpl.deleteFavoriteItem(userIdInput, itemIdInput));

    assertEquals(
        "No se encuentra el favorito de artículo con userId: 99 e itemId: 98", ex.getMessage());
    verify(favoriteItemRepository, never()).deleteById(any());
  }

  /** Comprueba que la edición devuelve el favorito con la nueva clave de usuario y artículo. */
  @Test
  void updateFavoriteReturnsTheFavoriteWithItsNewTarget() {
    FavoriteItemEntity updated = crearFavoriteItemEntity(2, 4);
    FavoriteItem expected = crearFavoriteItem(2, 4);
    when(academicItemRepository.existsById(4)).thenReturn(true);
    when(favoriteItemRepository.replaceTarget(2, 3, 4)).thenReturn(1);
    when(favoriteItemRepository.findById(new FavoriteItemId(2, 4)))
        .thenReturn(Optional.of(updated));
    when(favoriteItemOutConverter.toDomain(updated)).thenReturn(expected);

    assertEquals(expected, favoriteItemStorageImpl.updateFavoriteItem(2, 3, 4));
  }

  /** Comprueba que la edición se rechaza si el artículo de destino no existe. */
  @Test
  void updateFavoriteRejectsAMissingTarget() {
    assertThrows(
        AcademicItemNotFoundException.class,
        () -> favoriteItemStorageImpl.updateFavoriteItem(2, 3, 4));
    verify(favoriteItemRepository, never()).replaceTarget(2, 3, 4);
  }

  /** Comprueba que la edición se rechaza si no existe el favorito original. */
  @Test
  void updateFavoriteRejectsAMissingFavorite() {
    when(academicItemRepository.existsById(4)).thenReturn(true);

    assertThrows(
        FavoriteItemNotFoundException.class,
        () -> favoriteItemStorageImpl.updateFavoriteItem(2, 3, 4));
  }
}
