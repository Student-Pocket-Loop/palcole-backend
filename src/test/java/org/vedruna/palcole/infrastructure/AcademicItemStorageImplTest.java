package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.CategoryRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.persistance.exception.UserNotFoundException;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Tests unitarios de {@link AcademicItemStorageImpl}, adaptador de persistencia de artículos
 * académicos.
 */
@ExtendWith(MockitoExtension.class)
class AcademicItemStorageImplTest {

  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private AcademicItemOutConverter academicItemOutConverter;

  @Mock private UserRepository userRepository;

  @Mock private CategoryRepository categoryRepository;

  @Mock private MarketplaceTransactionRepository marketplaceTransactionRepository;

  @InjectMocks private AcademicItemStorageImpl academicItemStorageImpl;

  /**
   * Crea un artículo académico de dominio para pruebas.
   *
   * @param itemId identificador del artículo
   * @param title título del artículo
   * @return artículo de dominio configurado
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
   * Crea una entidad de persistencia de artículo académico para pruebas.
   *
   * @param itemId identificador del artículo
   * @param title título del artículo
   * @return entidad de artículo configurada
   */
  private AcademicItemEntity crearAcademicItemEntity(Integer itemId, String title) {
    AcademicItemEntity o = new AcademicItemEntity();
    o.setItemId(itemId);
    UserEntity studentRef = new UserEntity();
    studentRef.setUserId(1);
    o.setStudent(studentRef);
    CategoryEntity categoryRef = new CategoryEntity();
    categoryRef.setCategoryId(1);
    o.setCategory(categoryRef);
    o.setTitle(title);
    o.setDescription("En buen estado");
    o.setPrice(new BigDecimal("10.00"));
    o.setItemCondition(ItemCondition.USADO);
    o.setListingType(ListingType.VENTA);
    o.setSaleStatus(SaleStatus.DISPONIBLE);
    o.setPublishedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /** Comprueba que {@code selectAllAcademicItems} devuelve la página de artículos sin filtros. */
  @Test
  @DisplayName("Test storage selectAllAcademicItems Ok")
  void selectAllAcademicItemsOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();

    // ESPERADO
    PageModel<AcademicItem> pageModelEsperado =
        new PageModel<>(
            List.of(
                crearAcademicItem(1, "Calculadora"), crearAcademicItem(2, "Libro de Matemáticas")),
            2,
            1,
            2,
            10,
            0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<AcademicItemEntity> pageEntityMock =
        new PageImpl<>(
            List.of(
                crearAcademicItemEntity(1, "Calculadora"),
                crearAcademicItemEntity(2, "Libro de Matemáticas")),
            pageableMock,
            2);
    PageModel<AcademicItem> pageModelMock =
        new PageModel<>(
            List.of(
                crearAcademicItem(1, "Calculadora"), crearAcademicItem(2, "Libro de Matemáticas")),
            2,
            1,
            2,
            10,
            0);

    when(academicItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(academicItemRepository.findAll(pageableMock)).thenReturn(pageEntityMock);
    when(academicItemOutConverter.toAcademicItemPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<AcademicItem> res =
        academicItemStorageImpl.selectAllAcademicItems(pageableModelInput, searchCriteria);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(pageModelEsperado, res);
        });
  }

  /**
   * Comprueba que {@code selectAllAcademicItems} aplica conjuntamente los criterios de filtrado.
   */
  @Test
  @DisplayName("Test storage aplica conjuntamente los filtros de artículos")
  void selectAllAcademicItemsWithFiltersTest() {
    PageableModel pageableModel = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria criteria = new AcademicItemSearchCriteria();
    criteria.setMinPrice(new BigDecimal("5.00"));
    criteria.setMaxPrice(new BigDecimal("20.00"));
    criteria.setSaleStatus(SaleStatus.DISPONIBLE);
    criteria.setCategoryId(2);

    Pageable pageable = PageRequest.of(0, 10);
    Page<AcademicItemEntity> entityPage =
        new PageImpl<>(List.of(crearAcademicItemEntity(1, "Calculadora")), pageable, 1);
    PageModel<AcademicItem> expectedPage =
        new PageModel<>(List.of(crearAcademicItem(1, "Calculadora")), 1, 1, 1, 10, 0);

    when(academicItemOutConverter.toPageable(pageableModel)).thenReturn(pageable);
    when(academicItemRepository.findAll(
            org.mockito.ArgumentMatchers.<Specification<AcademicItemEntity>>any(), eq(pageable)))
        .thenReturn(entityPage);
    when(academicItemOutConverter.toAcademicItemPageModel(entityPage)).thenReturn(expectedPage);

    PageModel<AcademicItem> result =
        academicItemStorageImpl.selectAllAcademicItems(pageableModel, criteria);

    assertEquals(expectedPage, result);
    verify(academicItemRepository)
        .findAll(
            org.mockito.ArgumentMatchers.<Specification<AcademicItemEntity>>any(), eq(pageable));
    verify(academicItemRepository, never()).findAll(pageable);
  }

  /**
   * Comprueba que {@code selectAllAcademicItems} propaga la excepción si la ordenación es inválida.
   */
  @Test
  @DisplayName("Test storage selectAllAcademicItems Ko")
  void selectAllAcademicItemsKoTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "INVALID_SORT");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);

    when(academicItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(academicItemRepository.findAll(pageableMock))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                academicItemStorageImpl.selectAllAcademicItems(pageableModelInput, searchCriteria));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
    verify(academicItemOutConverter, never()).toAcademicItemPageModel(any());
  }

  /**
   * Comprueba que {@code selectAvailableAcademicItems} excluye al usuario autenticado y filtra por
   * estado disponible.
   */
  @Test
  @DisplayName("Test storage selectAvailableAcademicItems excluye al usuario y filtra DISPONIBLE")
  void selectAvailableAcademicItemsWithUserOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();

    // ESPERADO
    PageModel<AcademicItem> pageModelEsperado =
        new PageModel<>(List.of(crearAcademicItem(2, "Libro de Matemáticas")), 1, 1, 1, 10, 0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<AcademicItemEntity> pageEntityMock =
        new PageImpl<>(
            List.of(crearAcademicItemEntity(2, "Libro de Matemáticas")), pageableMock, 1);
    PageModel<AcademicItem> pageModelMock =
        new PageModel<>(List.of(crearAcademicItem(2, "Libro de Matemáticas")), 1, 1, 1, 10, 0);

    when(academicItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(academicItemRepository.findAll(
            org.mockito.ArgumentMatchers.<Specification<AcademicItemEntity>>any(),
            eq(pageableMock)))
        .thenReturn(pageEntityMock);
    when(academicItemOutConverter.toAcademicItemPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<AcademicItem> res =
        academicItemStorageImpl.selectAvailableAcademicItems(pageableModelInput, searchCriteria, 1);

    // VALIDACIONES
    assertEquals(pageModelEsperado, res);

    ArgumentCaptor<Specification<AcademicItemEntity>> specCaptor =
        ArgumentCaptor.forClass(Specification.class);
    verify(academicItemRepository).findAll(specCaptor.capture(), eq(pageableMock));

    Root<AcademicItemEntity> root = mock(Root.class);
    CriteriaQuery<?> query = mock(CriteriaQuery.class);
    CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
    Path<Object> saleStatusPath = mock(Path.class);
    Path<Object> studentPath = mock(Path.class);
    Path<Object> studentIdPath = mock(Path.class);

    when(root.get("saleStatus")).thenReturn(saleStatusPath);
    when(root.get("student")).thenReturn(studentPath);
    when(studentPath.get("userId")).thenReturn(studentIdPath);

    specCaptor.getValue().toPredicate(root, query, criteriaBuilder);

    verify(criteriaBuilder).equal(saleStatusPath, SaleStatus.DISPONIBLE);
    verify(criteriaBuilder).notEqual(studentIdPath, 1);
  }

  /**
   * Comprueba que {@code selectAvailableAcademicItems} devuelve artículos disponibles para un
   * visitante sin excluir usuario.
   */
  @Test
  @DisplayName("Test storage selectAvailableAcademicItems sin excluir usuario (visitante)")
  void selectAvailableAcademicItemsAnonymousOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();

    // ESPERADO
    PageModel<AcademicItem> pageModelEsperado =
        new PageModel<>(
            List.of(
                crearAcademicItem(1, "Calculadora"), crearAcademicItem(2, "Libro de Matemáticas")),
            2,
            1,
            2,
            10,
            0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<AcademicItemEntity> pageEntityMock =
        new PageImpl<>(
            List.of(
                crearAcademicItemEntity(1, "Calculadora"),
                crearAcademicItemEntity(2, "Libro de Matemáticas")),
            pageableMock,
            2);
    PageModel<AcademicItem> pageModelMock =
        new PageModel<>(
            List.of(
                crearAcademicItem(1, "Calculadora"), crearAcademicItem(2, "Libro de Matemáticas")),
            2,
            1,
            2,
            10,
            0);

    when(academicItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(academicItemRepository.findAll(
            org.mockito.ArgumentMatchers.<Specification<AcademicItemEntity>>any(),
            eq(pageableMock)))
        .thenReturn(pageEntityMock);
    when(academicItemOutConverter.toAcademicItemPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<AcademicItem> res =
        academicItemStorageImpl.selectAvailableAcademicItems(
            pageableModelInput, searchCriteria, null);

    // VALIDACIONES
    assertEquals(pageModelEsperado, res);

    ArgumentCaptor<Specification<AcademicItemEntity>> specCaptor =
        ArgumentCaptor.forClass(Specification.class);
    verify(academicItemRepository).findAll(specCaptor.capture(), eq(pageableMock));

    Root<AcademicItemEntity> root = mock(Root.class);
    CriteriaQuery<?> query = mock(CriteriaQuery.class);
    CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
    Path<Object> saleStatusPath = mock(Path.class);

    when(root.get("saleStatus")).thenReturn(saleStatusPath);

    specCaptor.getValue().toPredicate(root, query, criteriaBuilder);

    verify(criteriaBuilder).equal(saleStatusPath, SaleStatus.DISPONIBLE);
    verify(root, never()).get("student");
  }

  /**
   * Comprueba que {@code selectAvailableAcademicItems} aplica los filtros opcionales de búsqueda.
   */
  @Test
  @DisplayName("Test storage selectAvailableAcademicItems aplica filtros opcionales")
  void selectAvailableAcademicItemsWithFiltersTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();
    searchCriteria.setMinPrice(new BigDecimal("5.00"));
    searchCriteria.setMaxPrice(new BigDecimal("20.00"));
    searchCriteria.setCategoryId(2);
    searchCriteria.setSaleStatus(SaleStatus.RESERVADO);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<AcademicItemEntity> pageEntityMock =
        new PageImpl<>(
            List.of(crearAcademicItemEntity(2, "Libro de Matemáticas")), pageableMock, 1);
    PageModel<AcademicItem> pageModelMock =
        new PageModel<>(List.of(crearAcademicItem(2, "Libro de Matemáticas")), 1, 1, 1, 10, 0);

    when(academicItemOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(academicItemRepository.findAll(
            org.mockito.ArgumentMatchers.<Specification<AcademicItemEntity>>any(),
            eq(pageableMock)))
        .thenReturn(pageEntityMock);
    when(academicItemOutConverter.toAcademicItemPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    academicItemStorageImpl.selectAvailableAcademicItems(pageableModelInput, searchCriteria, 1);

    // VALIDACIONES
    ArgumentCaptor<Specification<AcademicItemEntity>> specCaptor =
        ArgumentCaptor.forClass(Specification.class);
    verify(academicItemRepository).findAll(specCaptor.capture(), eq(pageableMock));

    Root<AcademicItemEntity> root = mock(Root.class);
    CriteriaQuery<?> query = mock(CriteriaQuery.class);
    CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
    Path<Object> saleStatusPath = mock(Path.class);
    Path<Object> studentPath = mock(Path.class);
    Path<Object> studentIdPath = mock(Path.class);
    Path<BigDecimal> pricePath = mock(Path.class);
    Path<Object> categoryPath = mock(Path.class);
    Path<Object> categoryIdPath = mock(Path.class);

    when(root.get("saleStatus")).thenReturn(saleStatusPath);
    when(root.get("student")).thenReturn(studentPath);
    when(studentPath.get("userId")).thenReturn(studentIdPath);
    when(root.<BigDecimal>get("price")).thenReturn(pricePath);
    when(root.get("category")).thenReturn(categoryPath);
    when(categoryPath.get("categoryId")).thenReturn(categoryIdPath);

    specCaptor.getValue().toPredicate(root, query, criteriaBuilder);

    verify(criteriaBuilder).equal(saleStatusPath, SaleStatus.DISPONIBLE);
    verify(criteriaBuilder).greaterThanOrEqualTo(pricePath, new BigDecimal("5.00"));
    verify(criteriaBuilder).lessThanOrEqualTo(pricePath, new BigDecimal("20.00"));
    verify(criteriaBuilder).equal(categoryIdPath, 2);
    verify(criteriaBuilder, never()).equal(saleStatusPath, SaleStatus.RESERVADO);
  }

  /** Comprueba que {@code findAcademicItemById} devuelve el artículo cuando existe. */
  @Test
  @DisplayName("Test storage findAcademicItemById Ok")
  void findAcademicItemByIdOkTest() {

    // INPUT
    Integer itemIdInput = 1;

    // ESPERADO
    AcademicItem academicItemEsperado = crearAcademicItem(1, "Calculadora");

    // MOCKS
    AcademicItemEntity academicItemEntityMock = crearAcademicItemEntity(1, "Calculadora");
    AcademicItem academicItemMock = crearAcademicItem(1, "Calculadora");

    when(academicItemRepository.findById(itemIdInput))
        .thenReturn(Optional.of(academicItemEntityMock));
    when(academicItemOutConverter.toDomain(academicItemEntityMock)).thenReturn(academicItemMock);

    // EJECUCIÓN
    AcademicItem res = academicItemStorageImpl.findAcademicItemById(itemIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(academicItemEsperado, res);
        });
  }

  /** Comprueba que {@code findAcademicItemById} lanza excepción cuando el artículo no existe. */
  @Test
  @DisplayName("Test storage findAcademicItemById Ko")
  void findAcademicItemByIdKoTest() {

    // INPUT
    Integer itemIdInput = 99;

    // MOCKS
    when(academicItemRepository.findById(itemIdInput)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> academicItemStorageImpl.findAcademicItemById(itemIdInput));

    assertEquals("No se encuentra el artículo con id: 99", ex.getMessage());
    verify(academicItemOutConverter, never()).toDomain(any(AcademicItemEntity.class));
  }

  /** Comprueba que {@code updateAcademicItem} actualiza y devuelve el artículo cuando existe. */
  @Test
  @DisplayName("Test storage updateAcademicItem Ok")
  void updateAcademicItemOkTest() {

    // INPUT
    Integer itemIdInput = 1;
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora actualizada");

    // ESPERADO
    AcademicItem academicItemEsperado = crearAcademicItem(1, "Calculadora actualizada");

    // MOCKS
    AcademicItemEntity academicItemEntityExistenteMock = crearAcademicItemEntity(1, "Calculadora");
    AcademicItemEntity academicItemEntityGuardadoMock =
        crearAcademicItemEntity(1, "Calculadora actualizada");
    AcademicItem academicItemActualizadoMock = crearAcademicItem(1, "Calculadora actualizada");

    CategoryEntity categoryEntityMock = new CategoryEntity();
    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.of(academicItemEntityExistenteMock));
    when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryEntityMock));
    when(academicItemRepository.save(academicItemEntityExistenteMock))
        .thenReturn(academicItemEntityGuardadoMock);
    when(academicItemOutConverter.toDomain(academicItemEntityGuardadoMock))
        .thenReturn(academicItemActualizadoMock);

    // EJECUCIÓN
    AcademicItem res =
        academicItemStorageImpl.updateAcademicItem(itemIdInput, newAcademicItemInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals("Calculadora actualizada", academicItemEntityExistenteMock.getTitle());
          assertEquals(categoryEntityMock, academicItemEntityExistenteMock.getCategory());
          assertEquals(academicItemEsperado, res);
        });
  }

  /**
   * Comprueba que {@code updateAcademicItem} conserva los campos opcionales cuando llegan nulos.
   */
  @Test
  @DisplayName("Test storage updateAcademicItem conserva los opcionales que llegan nulos")
  void updateAcademicItemOpcionalesNulosTest() {

    // INPUT
    Integer itemIdInput = 1;
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora actualizada");
    newAcademicItemInput.setPrice(null);
    newAcademicItemInput.setListingType(null);
    newAcademicItemInput.setSaleStatus(null);

    // MOCKS
    CategoryEntity categoryEntityMock = new CategoryEntity();
    when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryEntityMock));
    AcademicItemEntity academicItemEntityExistenteMock = crearAcademicItemEntity(1, "Calculadora");
    AcademicItemEntity academicItemEntityGuardadoMock =
        crearAcademicItemEntity(1, "Calculadora actualizada");
    AcademicItem academicItemActualizadoMock = crearAcademicItem(1, "Calculadora actualizada");

    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.of(academicItemEntityExistenteMock));
    when(academicItemRepository.save(academicItemEntityExistenteMock))
        .thenReturn(academicItemEntityGuardadoMock);
    when(academicItemOutConverter.toDomain(academicItemEntityGuardadoMock))
        .thenReturn(academicItemActualizadoMock);

    // EJECUCIÓN
    AcademicItem res =
        academicItemStorageImpl.updateAcademicItem(itemIdInput, newAcademicItemInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(new BigDecimal("10.00"), academicItemEntityExistenteMock.getPrice());
          assertEquals(ListingType.VENTA, academicItemEntityExistenteMock.getListingType());
          assertEquals(SaleStatus.DISPONIBLE, academicItemEntityExistenteMock.getSaleStatus());
        });
  }

  /** Comprueba que {@code updateAcademicItem} lanza excepción cuando el artículo no existe. */
  @Test
  @DisplayName("Test storage updateAcademicItem Ko")
  void updateAcademicItemKoTest() {

    // INPUT
    Integer itemIdInput = 99;
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora actualizada");

    // MOCKS
    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> academicItemStorageImpl.updateAcademicItem(itemIdInput, newAcademicItemInput));

    assertEquals("No se encuentra el artículo con id: 99", ex.getMessage());
    verify(academicItemRepository, never()).save(any(AcademicItemEntity.class));
    verify(academicItemOutConverter, never()).toDomain(any(AcademicItemEntity.class));
  }

  /**
   * Comprueba que {@code updateAcademicItem} lanza excepción si la categoría asociada no existe.
   */
  @Test
  @DisplayName("Test storage updateAcademicItem Ko (category inexistente)")
  void updateAcademicItemKoCategoryNotFoundTest() {

    // INPUT
    Integer itemIdInput = 1;
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora actualizada");

    // MOCKS
    AcademicItemEntity academicItemEntityExistenteMock = crearAcademicItemEntity(1, "Calculadora");

    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.of(academicItemEntityExistenteMock));
    when(categoryRepository.findById(1)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> academicItemStorageImpl.updateAcademicItem(itemIdInput, newAcademicItemInput));

    assertNotNull(ex.getMessage());
    verify(academicItemRepository, never()).save(any(AcademicItemEntity.class));
  }

  /** Comprueba que un artículo reservado o entregado no se puede editar. */
  @Test
  void updateUnavailableAcademicItemTest() {
    Integer itemId = 1;
    for (SaleStatus saleStatus : List.of(SaleStatus.RESERVADO, SaleStatus.ENTREGADO)) {
      AcademicItemEntity item = crearAcademicItemEntity(itemId, "Libro");
      item.setSaleStatus(saleStatus);
      when(academicItemRepository.findAcademicItemForUpdateByItemId(itemId))
          .thenReturn(Optional.of(item));

      assertThrows(
          MarketplaceTransactionConflictException.class,
          () -> academicItemStorageImpl.updateAcademicItem(itemId, new AcademicItem()));
    }
    verify(academicItemRepository, never()).save(any());
  }

  /** Comprueba que {@code insertAcademicItem} persiste y devuelve el nuevo artículo. */
  @Test
  @DisplayName("Test storage insertAcademicItem Ok")
  void insertAcademicItemOkTest() {

    // INPUT
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora");

    // ESPERADO
    AcademicItem academicItemEsperado = crearAcademicItem(3, "Calculadora");

    // MOCKS
    AcademicItemEntity academicItemEntityNuevoMock = crearAcademicItemEntity(null, "Calculadora");
    AcademicItemEntity academicItemEntityGuardadoMock = crearAcademicItemEntity(3, "Calculadora");
    AcademicItem academicItemCreadoMock = crearAcademicItem(3, "Calculadora");

    UserEntity studentEntityMock = new UserEntity();
    CategoryEntity categoryEntityMock = new CategoryEntity();
    when(academicItemOutConverter.toEntity(newAcademicItemInput))
        .thenReturn(academicItemEntityNuevoMock);
    when(userRepository.findById(1)).thenReturn(Optional.of(studentEntityMock));
    when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryEntityMock));
    when(academicItemRepository.save(academicItemEntityNuevoMock))
        .thenReturn(academicItemEntityGuardadoMock);
    when(academicItemOutConverter.toDomain(academicItemEntityGuardadoMock))
        .thenReturn(academicItemCreadoMock);

    // EJECUCIÓN
    AcademicItem res = academicItemStorageImpl.insertAcademicItem(newAcademicItemInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(academicItemEsperado, res);
          assertEquals(studentEntityMock, academicItemEntityNuevoMock.getStudent());
          assertEquals(categoryEntityMock, academicItemEntityNuevoMock.getCategory());
        });
  }

  /**
   * Comprueba que {@code insertAcademicItem} propaga la excepción ante un conflicto de integridad.
   */
  @Test
  @DisplayName("Test storage insertAcademicItem Ko")
  void insertAcademicItemKoTest() {

    // INPUT
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora");

    // MOCKS
    AcademicItemEntity academicItemEntityNuevoMock = crearAcademicItemEntity(null, "Calculadora");

    UserEntity studentEntityMock = new UserEntity();
    CategoryEntity categoryEntityMock = new CategoryEntity();
    when(academicItemOutConverter.toEntity(newAcademicItemInput))
        .thenReturn(academicItemEntityNuevoMock);
    when(userRepository.findById(1)).thenReturn(Optional.of(studentEntityMock));
    when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryEntityMock));
    when(academicItemRepository.save(academicItemEntityNuevoMock))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> academicItemStorageImpl.insertAcademicItem(newAcademicItemInput));

    assertEquals("Conflicto con los datos existentes", ex.getMessage());
    verify(academicItemOutConverter, never()).toDomain(any(AcademicItemEntity.class));
  }

  /**
   * Comprueba que {@code insertAcademicItem} lanza excepción si el estudiante asociado no existe.
   */
  @Test
  @DisplayName("Test storage insertAcademicItem Ko (student inexistente)")
  void insertAcademicItemKoStudentNotFoundTest() {

    // INPUT
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora");

    // MOCKS
    AcademicItemEntity academicItemEntityNuevoMock = crearAcademicItemEntity(null, "Calculadora");

    when(academicItemOutConverter.toEntity(newAcademicItemInput))
        .thenReturn(academicItemEntityNuevoMock);
    when(userRepository.findById(1)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    UserNotFoundException ex =
        assertThrows(
            UserNotFoundException.class,
            () -> academicItemStorageImpl.insertAcademicItem(newAcademicItemInput));

    assertNotNull(ex.getMessage());
    verify(academicItemRepository, never()).save(any(AcademicItemEntity.class));
  }

  /**
   * Comprueba que {@code insertAcademicItem} lanza excepción si la categoría asociada no existe.
   */
  @Test
  @DisplayName("Test storage insertAcademicItem Ko (category inexistente)")
  void insertAcademicItemKoCategoryNotFoundTest() {

    // INPUT
    AcademicItem newAcademicItemInput = crearAcademicItem(null, "Calculadora");

    // MOCKS
    AcademicItemEntity academicItemEntityNuevoMock = crearAcademicItemEntity(null, "Calculadora");

    UserEntity studentEntityMock = new UserEntity();
    when(academicItemOutConverter.toEntity(newAcademicItemInput))
        .thenReturn(academicItemEntityNuevoMock);
    when(userRepository.findById(1)).thenReturn(Optional.of(studentEntityMock));
    when(categoryRepository.findById(1)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> academicItemStorageImpl.insertAcademicItem(newAcademicItemInput));

    assertNotNull(ex.getMessage());
    verify(academicItemRepository, never()).save(any(AcademicItemEntity.class));
  }

  /** Comprueba que el borrado de un artículo disponible elimina sus reservas canceladas. */
  @Test
  @DisplayName("Test storage deleteAcademicItem Ok")
  void deleteAcademicItemOkTest() {

    // INPUT
    Integer itemIdInput = 1;

    // MOCKS
    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.of(crearAcademicItemEntity(itemIdInput, "Libro")));

    // EJECUCIÓN
    academicItemStorageImpl.deleteAcademicItem(itemIdInput);

    // VALIDACIONES
    verify(marketplaceTransactionRepository)
        .deleteAllByItem_ItemIdAndStatus(itemIdInput, MarketplaceTransactionStatus.CANCELADO);
    verify(academicItemRepository).deleteById(itemIdInput);
  }

  /** Comprueba que el borrado se rechaza para artículos reservados o entregados. */
  @Test
  void deleteUnavailableAcademicItemTest() {
    Integer itemId = 1;
    for (SaleStatus saleStatus : List.of(SaleStatus.RESERVADO, SaleStatus.ENTREGADO)) {
      AcademicItemEntity item = crearAcademicItemEntity(itemId, "Libro");
      item.setSaleStatus(saleStatus);
      when(academicItemRepository.findAcademicItemForUpdateByItemId(itemId))
          .thenReturn(Optional.of(item));

      assertThrows(
          MarketplaceTransactionConflictException.class,
          () -> academicItemStorageImpl.deleteAcademicItem(itemId));
    }
    verify(academicItemRepository, never()).deleteById(any());
    verify(marketplaceTransactionRepository, never()).deleteAllByItem_ItemIdAndStatus(any(), any());
  }

  /** Comprueba que {@code deleteAcademicItem} lanza excepción cuando el artículo no existe. */
  @Test
  @DisplayName("Test storage deleteAcademicItem Ko")
  void deleteAcademicItemKoTest() {

    // INPUT
    Integer itemIdInput = 99;

    // MOCKS
    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> academicItemStorageImpl.deleteAcademicItem(itemIdInput));

    assertEquals("No se encuentra el artículo con id: 99", ex.getMessage());
    verify(academicItemRepository, never()).deleteById(any());
  }
}
