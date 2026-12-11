package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemEntity;

/**
 * Tests unitarios de {@link FavoriteItemOutConverter}, conversor de salida para artículos
 * favoritos.
 */
class FavoriteItemOutConverterTest {

  private final FavoriteItemOutConverter favoriteItemOutConverter =
      Mappers.getMapper(FavoriteItemOutConverter.class);

  /**
   * Crea un artículo favorito de dominio para pruebas.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return favorito de dominio configurado
   */
  private FavoriteItem crearFavoriteItem(Integer userId, Integer itemId) {
    FavoriteItem o = new FavoriteItem();
    o.setUserId(userId);
    o.setItemId(itemId);
    return o;
  }

  /**
   * Crea una entidad de persistencia de artículo favorito para pruebas.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return entidad de favorito configurada
   */
  private FavoriteItemEntity crearFavoriteItemEntity(Integer userId, Integer itemId) {
    FavoriteItemEntity o = new FavoriteItemEntity();
    o.setUserId(userId);
    o.setItemId(itemId);
    return o;
  }

  /** Comprueba que {@code toDomain} convierte correctamente una entidad de favorito a dominio. */
  @Test
  @DisplayName("Test converter toDomain Ok")
  void toDomainOkTest() {

    // INPUT
    FavoriteItemEntity favoriteItemEntityInput = crearFavoriteItemEntity(1, 10);

    // ESPERADO
    FavoriteItem favoriteItemEsperado = crearFavoriteItem(1, 10);

    // EJECUCIÓN
    FavoriteItem res = favoriteItemOutConverter.toDomain(favoriteItemEntityInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoriteItemEsperado, res);
        });
  }

  /** Comprueba que {@code toDomain} devuelve {@code null} cuando la entidad es nula. */
  @Test
  @DisplayName("Test converter toDomain Null")
  void toDomainNullTest() {

    // INPUT
    FavoriteItemEntity favoriteItemEntityInput = null;

    // EJECUCIÓN
    FavoriteItem res = favoriteItemOutConverter.toDomain(favoriteItemEntityInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toEntity} convierte correctamente un favorito de dominio a entidad. */
  @Test
  @DisplayName("Test converter toEntity Ok")
  void toEntityOkTest() {

    // INPUT
    FavoriteItem favoriteItemInput = crearFavoriteItem(1, 10);

    // ESPERADO
    FavoriteItemEntity favoriteItemEntityEsperado = crearFavoriteItemEntity(1, 10);

    // EJECUCIÓN
    FavoriteItemEntity res = favoriteItemOutConverter.toEntity(favoriteItemInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(favoriteItemEntityEsperado, res);
        });
  }

  /** Comprueba que {@code toEntity} devuelve {@code null} cuando el modelo de dominio es nulo. */
  @Test
  @DisplayName("Test converter toEntity Null")
  void toEntityNullTest() {

    // INPUT
    FavoriteItem favoriteItemInput = null;

    // EJECUCIÓN
    FavoriteItemEntity res = favoriteItemOutConverter.toEntity(favoriteItemInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toPageable} convierte una paginación sin ordenación. */
  @Test
  @DisplayName("Test converter toPageable Unsorted Ok")
  void toPageableUnsortedOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    Pageable pageableEsperado = PageRequest.of(0, 10);

    // EJECUCIÓN
    Pageable res = favoriteItemOutConverter.toPageable(pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageableEsperado, res);
        });
  }

  /** Comprueba que {@code toPageable} convierte una paginación con ordenación ascendente. */
  @Test
  @DisplayName("Test converter toPageable Sorted ASC Ok")
  void toPageableSortedAscOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "userId: ASC");

    // ESPERADO
    Pageable pageableEsperado = PageRequest.of(0, 10, Sort.by("userId").ascending());

    // EJECUCIÓN
    Pageable res = favoriteItemOutConverter.toPageable(pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageableEsperado, res);
        });
  }

  /** Comprueba que {@code toPageable} convierte una paginación con ordenación descendente. */
  @Test
  @DisplayName("Test converter toPageable Sorted DESC Ok")
  void toPageableSortedDescOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "userId: DESC");

    // ESPERADO
    Pageable pageableEsperado = PageRequest.of(0, 10, Sort.by("userId").descending());

    // EJECUCIÓN
    Pageable res = favoriteItemOutConverter.toPageable(pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageableEsperado, res);
        });
  }

  /** Comprueba que {@code toPageable} devuelve {@code null} cuando la entrada es nula. */
  @Test
  @DisplayName("Test converter toPageable Ko")
  void toPageableKoTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "FORMATO_INVALIDO");

    // EJECUCIÓN Y VALIDACIONES
    Pageable res = favoriteItemOutConverter.toPageable(pageableModelInput);
    assertEquals(PageRequest.of(0, 10, Sort.by("FORMATO_INVALIDO").ascending()), res);
  }

  /**
   * Comprueba que {@code toFavoriteItemPageModel} convierte una página de entidades a página de
   * dominio.
   */
  @Test
  @DisplayName("Test converter toFavoriteItemPageModel Ok")
  void toFavoriteItemPageModelOkTest() {

    // INPUT
    Pageable pageable = PageRequest.of(0, 10);
    Page<FavoriteItemEntity> pageInput =
        new PageImpl<>(
            List.of(crearFavoriteItemEntity(1, 10), crearFavoriteItemEntity(2, 20)), pageable, 2);

    // ESPERADO
    PageModel<FavoriteItem> pageModelEsperado =
        new PageModel<>(
            List.of(crearFavoriteItem(1, 10), crearFavoriteItem(2, 20)), 2, 1, 2, 10, 0);

    // EJECUCIÓN
    PageModel<FavoriteItem> res = favoriteItemOutConverter.toFavoriteItemPageModel(pageInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(pageModelEsperado, res);
        });
  }

  /**
   * Comprueba que {@code toFavoriteItemPageModel} devuelve {@code null} cuando la página es nula.
   */
  @Test
  @DisplayName("Test converter toFavoriteItemPageModel Ko")
  void toFavoriteItemPageModelKoTest() {

    // INPUT
    Page<FavoriteItemEntity> pageInput = null;

    // EJECUCIÓN Y VALIDACIONES
    assertThrows(
        NullPointerException.class,
        () -> favoriteItemOutConverter.toFavoriteItemPageModel(pageInput));
  }
}
