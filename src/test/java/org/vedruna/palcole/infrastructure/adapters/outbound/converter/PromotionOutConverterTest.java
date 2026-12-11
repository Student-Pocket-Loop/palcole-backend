package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.PromotionEntity;

/** Tests unitarios de {@link PromotionOutConverter}, conversor de salida para promociones. */
class PromotionOutConverterTest {

  private final PromotionOutConverter promotionOutConverter =
      Mappers.getMapper(PromotionOutConverter.class);

  /**
   * Crea una promoción de dominio para pruebas.
   *
   * @param promotionId identificador de la promoción
   * @param title título de la promoción
   * @return promoción de dominio configurada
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
   * Crea una entidad de persistencia de promoción para pruebas.
   *
   * @param promotionId identificador de la promoción
   * @param title título de la promoción
   * @return entidad de promoción configurada
   */
  private PromotionEntity crearPromotionEntity(Integer promotionId, String title) {
    PromotionEntity o = new PromotionEntity();
    o.setPromotionId(promotionId);
    CategoryEntity categoryRef = new CategoryEntity();
    categoryRef.setCategoryId(1);
    o.setCategory(categoryRef);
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

  /** Comprueba que {@code toDomain} convierte correctamente una entidad de promoción a dominio. */
  @Test
  @DisplayName("Test converter toDomain Ok")
  void toDomainOkTest() {

    // INPUT
    PromotionEntity promotionEntityInput = crearPromotionEntity(1, "Papelería");

    // ESPERADO
    Promotion promotionEsperado = crearPromotion(1, "Papelería");

    // EJECUCIÓN
    Promotion res = promotionOutConverter.toDomain(promotionEntityInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(promotionEsperado, res);
        });
  }

  /** Comprueba que {@code toDomain} devuelve {@code null} cuando la entidad es nula. */
  @Test
  @DisplayName("Test converter toDomain Null")
  void toDomainNullTest() {

    // INPUT
    PromotionEntity promotionEntityInput = null;

    // EJECUCIÓN
    Promotion res = promotionOutConverter.toDomain(promotionEntityInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toEntity} convierte correctamente una promoción de dominio a entidad. */
  @Test
  @DisplayName("Test converter toEntity Ok")
  void toEntityOkTest() {

    // INPUT
    Promotion promotionInput = crearPromotion(1, "Papelería");

    // ESPERADO
    PromotionEntity promotionEntityEsperado = crearPromotionEntity(1, "Papelería");
    promotionEntityEsperado.setCategory(null); // la relación la resuelve el storage

    // EJECUCIÓN
    PromotionEntity res = promotionOutConverter.toEntity(promotionInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(promotionEntityEsperado, res);
        });
  }

  /** Comprueba que {@code toEntity} devuelve {@code null} cuando el modelo de dominio es nulo. */
  @Test
  @DisplayName("Test converter toEntity Null")
  void toEntityNullTest() {

    // INPUT
    Promotion promotionInput = null;

    // EJECUCIÓN
    PromotionEntity res = promotionOutConverter.toEntity(promotionInput);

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
    Pageable res = promotionOutConverter.toPageable(pageableModelInput);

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
    PageableModel pageableModelInput = new PageableModel(0, 10, "promotionId: ASC");

    // ESPERADO
    Pageable pageableEsperado = PageRequest.of(0, 10, Sort.by("promotionId").ascending());

    // EJECUCIÓN
    Pageable res = promotionOutConverter.toPageable(pageableModelInput);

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
    PageableModel pageableModelInput = new PageableModel(0, 10, "promotionId: DESC");

    // ESPERADO
    Pageable pageableEsperado = PageRequest.of(0, 10, Sort.by("promotionId").descending());

    // EJECUCIÓN
    Pageable res = promotionOutConverter.toPageable(pageableModelInput);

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
    Pageable res = promotionOutConverter.toPageable(pageableModelInput);
    assertEquals(PageRequest.of(0, 10, Sort.by("FORMATO_INVALIDO").ascending()), res);
  }

  /**
   * Comprueba que {@code toPromotionPageModel} convierte una página de entidades a página de
   * dominio.
   */
  @Test
  @DisplayName("Test converter toPromotionPageModel Ok")
  void toPromotionPageModelOkTest() {

    // INPUT
    Pageable pageable = PageRequest.of(0, 10);
    Page<PromotionEntity> pageInput =
        new PageImpl<>(
            List.of(crearPromotionEntity(1, "Papelería"), crearPromotionEntity(2, "Mochilas")),
            pageable,
            2);

    // ESPERADO
    PageModel<Promotion> pageModelEsperado =
        new PageModel<>(
            List.of(crearPromotion(1, "Papelería"), crearPromotion(2, "Mochilas")), 2, 1, 2, 10, 0);

    // EJECUCIÓN
    PageModel<Promotion> res = promotionOutConverter.toPromotionPageModel(pageInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(pageModelEsperado, res);
        });
  }

  /** Comprueba que {@code toPromotionPageModel} devuelve {@code null} cuando la página es nula. */
  @Test
  @DisplayName("Test converter toPromotionPageModel Ko")
  void toPromotionPageModelKoTest() {

    // INPUT
    Page<PromotionEntity> pageInput = null;

    // EJECUCIÓN Y VALIDACIONES
    assertThrows(
        NullPointerException.class, () -> promotionOutConverter.toPromotionPageModel(pageInput));
  }
}
