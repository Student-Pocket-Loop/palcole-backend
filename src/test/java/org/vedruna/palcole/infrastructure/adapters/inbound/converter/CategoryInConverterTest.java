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
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.categories.CategoryDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.categories.InsertCategoryDTO;

/** Tests unitarios de {@link CategoryInConverter}, conversor de entrada para categorías. */
class CategoryInConverterTest {

  private final CategoryInConverter converter = Mappers.getMapper(CategoryInConverter.class);

  /**
   * Crea una categoría de dominio para pruebas.
   *
   * @param categoryId identificador de la categoría
   * @param name nombre de la categoría
   * @return categoría de dominio configurada
   */
  private Category crearCategory(Integer categoryId, String name) {
    Category o = new Category();
    o.setCategoryId(categoryId);
    o.setName(name);
    return o;
  }

  /**
   * Crea un DTO de categoría para pruebas.
   *
   * @param categoryId identificador de la categoría
   * @param name nombre de la categoría
   * @return DTO de categoría configurado
   */
  private CategoryDTO crearCategoryDTO(Integer categoryId, String name) {
    CategoryDTO o = new CategoryDTO();
    o.setCategoryId(categoryId);
    o.setName(name);
    return o;
  }

  /**
   * Crea un DTO de alta de categoría para pruebas.
   *
   * @param name nombre de la categoría
   * @return DTO de inserción configurado
   */
  private InsertCategoryDTO crearInsertCategoryDTO(String name) {
    InsertCategoryDTO o = new InsertCategoryDTO();
    o.setName(name);
    return o;
  }

  /** Comprueba que {@code toDto} convierte correctamente una categoría de dominio a DTO. */
  @Test
  @DisplayName("Test converter inbound toDto Ok")
  void toDtoOkTest() {

    // INPUT
    Category categoryInput = crearCategory(1, "Libros");

    // ESPERADO
    CategoryDTO dtoEsperado = crearCategoryDTO(1, "Libros");

    // EJECUCIÓN
    CategoryDTO res = converter.toDto(categoryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(dtoEsperado, res);
        });
  }

  /** Comprueba que {@code toDto} devuelve {@code null} cuando la categoría es nula. */
  @Test
  @DisplayName("Test converter inbound toDto Null")
  void toDtoNullTest() {

    // INPUT
    Category categoryInput = null;

    // EJECUCIÓN
    CategoryDTO res = converter.toDto(categoryInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toDomain} convierte un DTO de inserción en categoría de dominio. */
  @Test
  @DisplayName("Test converter inbound toDomainInsert Ok")
  void toDomainInsertOkTest() {

    // INPUT
    InsertCategoryDTO dtoInput = crearInsertCategoryDTO("Libros");

    // EJECUCIÓN
    Category res = converter.toDomainInsert(dtoInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertNull(res.getCategoryId());
          assertEquals(dtoInput.getName(), res.getName());
        });
  }

  /** Comprueba que {@code toDomain} devuelve {@code null} cuando el DTO de inserción es nulo. */
  @Test
  @DisplayName("Test converter inbound toDomainInsert Null")
  void toDomainInsertNullTest() {

    // INPUT
    InsertCategoryDTO dtoInput = null;

    // EJECUCIÓN
    Category res = converter.toDomainInsert(dtoInput);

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
    Pageable pageableInput = PageRequest.of(0, 10, Sort.by("categoryId").ascending());

    // EJECUCIÓN
    PageableModel res = converter.toPageableModel(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals(0, res.getPage());
          assertEquals(10, res.getSize());
          assertEquals("categoryId: ASC", res.getSort());
        });
  }

  /** Comprueba que {@code toCategoriesPage} convierte una página sin ordenación. */
  @Test
  @DisplayName("Test converter inbound toCategoriesPage Ok (sin ordenar)")
  void toCategoriesPageUnsortedOkTest() {

    // INPUT
    PageModel<Category> pageModelInput =
        new PageModel<>(
            List.of(crearCategory(1, "Libros"), crearCategory(2, "Apuntes")), 2, 1, 2, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    Page<CategoryDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearCategoryDTO(1, "Libros"), crearCategoryDTO(2, "Apuntes")),
            PageRequest.of(0, 10),
            2);

    // EJECUCIÓN
    Page<CategoryDTO> res = converter.toCategoriesPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(2, res.getTotalElements());
          assertEquals(pageEsperado, res);
        });
  }

  /** Comprueba que {@code toCategoriesPage} convierte una página con orden ascendente. */
  @Test
  @DisplayName("Test converter inbound toCategoriesPage Ok (orden ascendente)")
  void toCategoriesPageAscOkTest() {

    // INPUT
    PageModel<Category> pageModelInput =
        new PageModel<>(List.of(crearCategory(1, "Libros")), 1, 1, 1, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "categoryId: ASC");

    // ESPERADO
    Page<CategoryDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearCategoryDTO(1, "Libros")),
            PageRequest.of(0, 10, Sort.by("categoryId").ascending()),
            1);

    // EJECUCIÓN
    Page<CategoryDTO> res = converter.toCategoriesPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageEsperado, res);
          assertEquals(Sort.by("categoryId").ascending(), res.getPageable().getSort());
        });
  }

  /** Comprueba que {@code toCategoriesPage} convierte una página con orden descendente. */
  @Test
  @DisplayName("Test converter inbound toCategoriesPage Ok (orden descendente)")
  void toCategoriesPageDescOkTest() {

    // INPUT
    PageModel<Category> pageModelInput =
        new PageModel<>(List.of(crearCategory(1, "Libros")), 1, 1, 1, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "categoryId: DESC");

    // ESPERADO
    Page<CategoryDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearCategoryDTO(1, "Libros")),
            PageRequest.of(0, 10, Sort.by("categoryId").descending()),
            1);

    // EJECUCIÓN
    Page<CategoryDTO> res = converter.toCategoriesPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageEsperado, res);
          assertEquals(Sort.by("categoryId").descending(), res.getPageable().getSort());
        });
  }
}
