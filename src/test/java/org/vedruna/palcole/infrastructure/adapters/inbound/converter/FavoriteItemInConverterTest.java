package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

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
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem.FavoriteItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem.InsertFavoriteItemDTO;

/**
 * Tests unitarios de {@link FavoriteItemInConverter}, conversor de entrada para artículos
 * favoritos.
 */
class FavoriteItemInConverterTest {

  private final FavoriteItemInConverter converter =
      Mappers.getMapper(FavoriteItemInConverter.class);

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
   * Crea un DTO de artículo favorito para pruebas.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return DTO de favorito configurado
   */
  private FavoriteItemDTO crearFavoriteItemDTO(Integer userId, Integer itemId) {
    FavoriteItemDTO o = new FavoriteItemDTO();
    o.setUserId(userId);
    o.setItemId(itemId);
    return o;
  }

  /**
   * Crea un DTO de alta de artículo favorito para pruebas.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return DTO de inserción configurado
   */
  private InsertFavoriteItemDTO crearInsertFavoriteItemDTO(Integer userId, Integer itemId) {
    InsertFavoriteItemDTO o = new InsertFavoriteItemDTO();
    o.setUserId(userId);
    o.setItemId(itemId);
    return o;
  }

  /** Comprueba que {@code toDto} convierte correctamente un favorito de dominio a DTO. */
  @Test
  @DisplayName("Test converter inbound toDto Ok")
  void toDtoOkTest() {

    // INPUT
    FavoriteItem favoriteItemInput = crearFavoriteItem(1, 10);

    // ESPERADO
    FavoriteItemDTO dtoEsperado = crearFavoriteItemDTO(1, 10);

    // EJECUCIÓN
    FavoriteItemDTO res = converter.toDto(favoriteItemInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(dtoEsperado, res);
        });
  }

  /** Comprueba que {@code toDto} devuelve {@code null} cuando el favorito es nulo. */
  @Test
  @DisplayName("Test converter inbound toDto Null")
  void toDtoNullTest() {

    // INPUT
    FavoriteItem favoriteItemInput = null;

    // EJECUCIÓN
    FavoriteItemDTO res = converter.toDto(favoriteItemInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toDomain} convierte un DTO de inserción en favorito de dominio. */
  @Test
  @DisplayName("Test converter inbound toDomainInsert Ok")
  void toDomainInsertOkTest() {

    // INPUT
    InsertFavoriteItemDTO dtoInput = crearInsertFavoriteItemDTO(1, 10);

    // EJECUCIÓN
    FavoriteItem res = converter.toDomainInsert(dtoInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(dtoInput.getUserId(), res.getUserId());
          assertEquals(dtoInput.getItemId(), res.getItemId());
        });
  }

  /** Comprueba que {@code toDomain} devuelve {@code null} cuando el DTO de inserción es nulo. */
  @Test
  @DisplayName("Test converter inbound toDomainInsert Null")
  void toDomainInsertNullTest() {

    // INPUT
    InsertFavoriteItemDTO dtoInput = null;

    // EJECUCIÓN
    FavoriteItem res = converter.toDomainInsert(dtoInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toPageableModel} convierte una paginación sin ordenación. */
  @Test
  @DisplayName("Test converter inbound toPageableModel Ok (sin ordenar)")
  void toPageableModelUnsortedOkTest() {

    // INPUT
    Pageable pageableInput = PageRequest.of(1, 5);

    // EJECUCIÓN
    PageableModel res = converter.toPageableModel(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals(1, res.getPage());
          assertEquals(5, res.getSize());
          assertEquals("UNSORTED", res.getSort());
        });
  }

  /** Comprueba que {@code toPageableModel} convierte una paginación con ordenación. */
  @Test
  @DisplayName("Test converter inbound toPageableModel Ok (ordenado)")
  void toPageableModelSortedOkTest() {

    // INPUT
    Pageable pageableInput = PageRequest.of(0, 10, Sort.by("userId").ascending());

    // EJECUCIÓN
    PageableModel res = converter.toPageableModel(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals(0, res.getPage());
          assertEquals(10, res.getSize());
          assertEquals("userId: ASC", res.getSort());
        });
  }

  /** Comprueba que {@code toFavoriteItemsPage} convierte una página sin ordenación. */
  @Test
  @DisplayName("Test converter inbound toFavoriteItemsPage Ok (sin ordenar)")
  void toFavoriteItemsPageUnsortedOkTest() {

    // INPUT
    PageModel<FavoriteItem> pageModelInput =
        new PageModel<>(
            List.of(crearFavoriteItem(1, 10), crearFavoriteItem(2, 20)), 2, 1, 2, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    Page<FavoriteItemDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearFavoriteItemDTO(1, 10), crearFavoriteItemDTO(2, 20)),
            PageRequest.of(0, 10),
            2);

    // EJECUCIÓN
    Page<FavoriteItemDTO> res = converter.toFavoriteItemsPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(2, res.getTotalElements());
          assertEquals(pageEsperado, res);
        });
  }

  /** Comprueba que {@code toFavoriteItemsPage} convierte una página con orden ascendente. */
  @Test
  @DisplayName("Test converter inbound toFavoriteItemsPage Ok (orden ascendente)")
  void toFavoriteItemsPageAscOkTest() {

    // INPUT
    PageModel<FavoriteItem> pageModelInput =
        new PageModel<>(List.of(crearFavoriteItem(1, 10)), 1, 1, 1, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "userId: ASC");

    // ESPERADO
    Page<FavoriteItemDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearFavoriteItemDTO(1, 10)),
            PageRequest.of(0, 10, Sort.by("userId").ascending()),
            1);

    // EJECUCIÓN
    Page<FavoriteItemDTO> res = converter.toFavoriteItemsPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageEsperado, res);
          assertEquals(Sort.by("userId").ascending(), res.getPageable().getSort());
        });
  }

  /** Comprueba que {@code toFavoriteItemsPage} convierte una página con orden descendente. */
  @Test
  @DisplayName("Test converter inbound toFavoriteItemsPage Ok (orden descendente)")
  void toFavoriteItemsPageDescOkTest() {

    // INPUT
    PageModel<FavoriteItem> pageModelInput =
        new PageModel<>(List.of(crearFavoriteItem(1, 10)), 1, 1, 1, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "userId: DESC");

    // ESPERADO
    Page<FavoriteItemDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearFavoriteItemDTO(1, 10)),
            PageRequest.of(0, 10, Sort.by("userId").descending()),
            1);

    // EJECUCIÓN
    Page<FavoriteItemDTO> res = converter.toFavoriteItemsPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageEsperado, res);
          assertEquals(Sort.by("userId").descending(), res.getPageable().getSort());
        });
  }
}
