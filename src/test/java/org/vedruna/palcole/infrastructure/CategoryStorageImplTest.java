package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.CategoryOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.CategoryRepository;

/**
 * Tests unitarios de {@link CategoryStorageImpl}, adaptador de persistencia de categorías.
 *
 * <p>Se simulan con Mockito {@link CategoryRepository} y {@link CategoryOutConverter} para validar
 * la paginación, la conversión entre entidad y dominio y el tratamiento de errores de negocio y de
 * integridad.
 */
@ExtendWith(MockitoExtension.class)
class CategoryStorageImplTest {

  @Mock private CategoryRepository categoryRepository;

  @Mock private CategoryOutConverter categoryOutConverter;

  @InjectMocks private CategoryStorageImpl categoryStorageImpl;

  /**
   * Crea una categoría de dominio con el identificador y el nombre indicados.
   *
   * @param categoryId identificador de la categoría; puede ser {@code null} en un alta
   * @param name nombre de la categoría
   * @return categoría de dominio para las pruebas
   */
  private Category crearCategory(Integer categoryId, String name) {
    Category o = new Category();
    o.setCategoryId(categoryId);
    o.setName(name);
    return o;
  }

  /**
   * Crea una entidad de persistencia de categoría con el identificador y el nombre indicados.
   *
   * @param categoryId identificador de la entidad; puede ser {@code null} antes de persistir
   * @param name nombre de la categoría
   * @return entidad de categoría para las pruebas
   */
  private CategoryEntity crearCategoryEntity(Integer categoryId, String name) {
    CategoryEntity o = new CategoryEntity();
    o.setCategoryId(categoryId);
    o.setName(name);
    return o;
  }

  /**
   * Comprueba que {@code selectAllCategories} devuelve la página de categorías del repositorio.
   *
   * <p>Entrada: paginación {@code (0, 10, "UNSORTED")}. Resultado esperado: {@link PageModel} con
   * las categorías {@code "Libros"} y {@code "Apuntes"} y sus metadatos de paginación.
   */
  @Test
  @DisplayName("Test storage selectAllCategories Ok")
  void selectAllCategoriesOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    PageModel<Category> pageModelEsperado =
        new PageModel<>(
            List.of(crearCategory(1, "Libros"), crearCategory(2, "Apuntes")), 2, 1, 2, 10, 0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<CategoryEntity> pageEntityMock =
        new PageImpl<>(
            List.of(crearCategoryEntity(1, "Libros"), crearCategoryEntity(2, "Apuntes")),
            pageableMock,
            2);
    PageModel<Category> pageModelMock =
        new PageModel<>(
            List.of(crearCategory(1, "Libros"), crearCategory(2, "Apuntes")), 2, 1, 2, 10, 0);

    when(categoryOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(categoryRepository.findAll(pageableMock)).thenReturn(pageEntityMock);
    when(categoryOutConverter.toCategoryPageModel(pageEntityMock)).thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<Category> res = categoryStorageImpl.selectAllCategories(pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(pageModelEsperado, res);
        });
  }

  /**
   * Verifica que un criterio de ordenación inválido se propaga sin convertir la página.
   *
   * <p>Entrada: paginación con {@code "INVALID_SORT"}; el repositorio lanza {@link
   * IllegalArgumentException}. Resultado esperado: la excepción con el mensaje {@code "Propiedad de
   * ordenación inválida"} y ninguna llamada a {@code toCategoryPageModel}.
   */
  @Test
  @DisplayName("Test storage selectAllCategories Ko")
  void selectAllCategoriesKoTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "INVALID_SORT");

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);

    when(categoryOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(categoryRepository.findAll(pageableMock))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> categoryStorageImpl.selectAllCategories(pageableModelInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
    verify(categoryOutConverter, never()).toCategoryPageModel(any());
  }

  /**
   * Comprueba que {@code findCategoryById} devuelve la categoría convertida al dominio.
   *
   * <p>Entrada: id {@code 1} existente. Resultado esperado: categoría de dominio con id 1 y nombre
   * {@code "Libros"}.
   */
  @Test
  @DisplayName("Test storage findCategoryById Ok")
  void findCategoryByIdOkTest() {

    // INPUT
    Integer categoryIdInput = 1;

    // ESPERADO
    Category categoryEsperado = crearCategory(1, "Libros");

    // MOCKS
    CategoryEntity categoryEntityMock = crearCategoryEntity(1, "Libros");
    Category categoryMock = crearCategory(1, "Libros");

    when(categoryRepository.findById(categoryIdInput)).thenReturn(Optional.of(categoryEntityMock));
    when(categoryOutConverter.toDomain(categoryEntityMock)).thenReturn(categoryMock);

    // EJECUCIÓN
    Category res = categoryStorageImpl.findCategoryById(categoryIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(categoryEsperado, res);
        });
  }

  /**
   * Verifica el error al buscar una categoría inexistente.
   *
   * <p>Entrada: id {@code 99} inexistente. Resultado esperado: {@link CategoryNotFoundException}
   * con el mensaje {@code "No se encuentra la categoría con id: 99"} y sin invocar al converter.
   */
  @Test
  @DisplayName("Test storage findCategoryById Ko")
  void findCategoryByIdKoTest() {

    // INPUT
    Integer categoryIdInput = 99;

    // MOCKS
    when(categoryRepository.findById(categoryIdInput)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> categoryStorageImpl.findCategoryById(categoryIdInput));

    assertEquals("No se encuentra la categoría con id: 99", ex.getMessage());
    verify(categoryOutConverter, never()).toDomain(any(CategoryEntity.class));
  }

  /**
   * Comprueba que {@code updateCategory} modifica y persiste la categoría existente.
   *
   * <p>Entrada: id {@code 1} y categoría con nombre {@code "Material escolar"}. Resultado esperado:
   * entidad actualizada con el nuevo nombre y categoría de dominio resultante.
   */
  @Test
  @DisplayName("Test storage updateCategory Ok")
  void updateCategoryOkTest() {

    // INPUT
    Integer categoryIdInput = 1;
    Category newCategoryInput = crearCategory(null, "Material escolar");

    // ESPERADO
    Category categoryEsperado = crearCategory(1, "Material escolar");

    // MOCKS
    CategoryEntity categoryEntityExistenteMock = crearCategoryEntity(1, "Libros");
    CategoryEntity categoryEntityGuardadoMock = crearCategoryEntity(1, "Material escolar");
    Category categoryActualizadoMock = crearCategory(1, "Material escolar");

    when(categoryRepository.findById(categoryIdInput))
        .thenReturn(Optional.of(categoryEntityExistenteMock));
    when(categoryRepository.save(categoryEntityExistenteMock))
        .thenReturn(categoryEntityGuardadoMock);
    when(categoryOutConverter.toDomain(categoryEntityGuardadoMock))
        .thenReturn(categoryActualizadoMock);

    // EJECUCIÓN
    Category res = categoryStorageImpl.updateCategory(categoryIdInput, newCategoryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals("Material escolar", categoryEntityExistenteMock.getName());
          assertEquals(categoryEsperado, res);
        });
  }

  /**
   * Verifica que actualizar una categoría inexistente falla antes de guardar.
   *
   * <p>Entrada: id {@code 99} inexistente. Resultado esperado: {@link CategoryNotFoundException}
   * con el mensaje {@code "No se encuentra la categoría con id: 99"}; no se guarda ni se convierte.
   */
  @Test
  @DisplayName("Test storage updateCategory Ko")
  void updateCategoryKoTest() {

    // INPUT
    Integer categoryIdInput = 99;
    Category newCategoryInput = crearCategory(null, "Material escolar");

    // MOCKS
    when(categoryRepository.findById(categoryIdInput)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> categoryStorageImpl.updateCategory(categoryIdInput, newCategoryInput));

    assertEquals("No se encuentra la categoría con id: 99", ex.getMessage());
    verify(categoryRepository, never()).save(any(CategoryEntity.class));
    verify(categoryOutConverter, never()).toDomain(any(CategoryEntity.class));
  }

  /**
   * Comprueba que {@code insertCategory} convierte, guarda y devuelve la categoría creada.
   *
   * <p>Entrada: categoría sin id y nombre {@code "Libros"}. Resultado esperado: categoría de
   * dominio con el id {@code 3} generado por el repositorio.
   */
  @Test
  @DisplayName("Test storage insertCategory Ok")
  void insertCategoryOkTest() {

    // INPUT
    Category newCategoryInput = crearCategory(null, "Libros");

    // ESPERADO
    Category categoryEsperado = crearCategory(3, "Libros");

    // MOCKS
    CategoryEntity categoryEntityNuevoMock = crearCategoryEntity(null, "Libros");
    CategoryEntity categoryEntityGuardadoMock = crearCategoryEntity(3, "Libros");
    Category categoryCreadoMock = crearCategory(3, "Libros");

    when(categoryOutConverter.toEntity(newCategoryInput)).thenReturn(categoryEntityNuevoMock);
    when(categoryRepository.save(categoryEntityNuevoMock)).thenReturn(categoryEntityGuardadoMock);
    when(categoryOutConverter.toDomain(categoryEntityGuardadoMock)).thenReturn(categoryCreadoMock);

    // EJECUCIÓN
    Category res = categoryStorageImpl.insertCategory(newCategoryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(categoryEsperado, res);
        });
  }

  /**
   * Verifica que un conflicto de integridad al insertar una categoría se propaga.
   *
   * <p>Entrada: categoría duplicada; {@code save} lanza {@link DataIntegrityViolationException}.
   * Resultado esperado: la excepción con el mensaje {@code "Conflicto con los datos existentes"} y
   * sin conversión posterior.
   */
  @Test
  @DisplayName("Test storage insertCategory Ko")
  void insertCategoryKoTest() {

    // INPUT
    Category newCategoryInput = crearCategory(null, "Libros");

    // MOCKS
    CategoryEntity categoryEntityNuevoMock = crearCategoryEntity(null, "Libros");

    when(categoryOutConverter.toEntity(newCategoryInput)).thenReturn(categoryEntityNuevoMock);
    when(categoryRepository.save(categoryEntityNuevoMock))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> categoryStorageImpl.insertCategory(newCategoryInput));

    assertEquals("Conflicto con los datos existentes", ex.getMessage());
    verify(categoryOutConverter, never()).toDomain(any(CategoryEntity.class));
  }

  /**
   * Comprueba que {@code deleteCategory} elimina la categoría existente.
   *
   * <p>Entrada: id {@code 1} existente. Resultado esperado: se invoca {@code existsById} y {@code
   * deleteById} con ese identificador.
   */
  @Test
  @DisplayName("Test storage deleteCategory Ok")
  void deleteCategoryOkTest() {

    // INPUT
    Integer categoryIdInput = 1;

    // MOCKS
    when(categoryRepository.existsById(categoryIdInput)).thenReturn(true);
    doNothing().when(categoryRepository).deleteById(categoryIdInput);

    // EJECUCIÓN
    categoryStorageImpl.deleteCategory(categoryIdInput);

    // VALIDACIONES
    verify(categoryRepository).existsById(categoryIdInput);
    verify(categoryRepository).deleteById(categoryIdInput);
  }

  /**
   * Verifica que eliminar una categoría inexistente lanza la excepción de dominio.
   *
   * <p>Entrada: id {@code 99} inexistente. Resultado esperado: {@link CategoryNotFoundException}
   * con el mensaje {@code "No se encuentra la categoría con id: 99"} y sin borrado.
   */
  @Test
  @DisplayName("Test storage deleteCategory Ko")
  void deleteCategoryKoTest() {

    // INPUT
    Integer categoryIdInput = 99;

    // MOCKS
    when(categoryRepository.existsById(categoryIdInput)).thenReturn(false);

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> categoryStorageImpl.deleteCategory(categoryIdInput));

    assertEquals("No se encuentra la categoría con id: 99", ex.getMessage());
    verify(categoryRepository, never()).deleteById(any());
  }
}
