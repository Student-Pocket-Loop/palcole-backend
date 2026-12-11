package org.vedruna.palcole.application.academicItems;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

@ExtendWith(MockitoExtension.class)
class SelectAvailableAcademicItemsUseCaseImplTest {

  @Mock private AcademicItemStorage academicItemStorage;

  @InjectMocks
  private SelectAvailableAcademicItemsUseCaseImpl selectAvailableAcademicItemsUseCaseImpl;

  private AcademicItem crearAcademicItem(Integer itemId, String title) {
    AcademicItem o = new AcademicItem();
    o.setItemId(itemId);
    o.setStudentId(2);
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

  @Test
  @DisplayName("Test caso de uso selectAvailableAcademicItems Ok (excluyendo usuario)")
  void selectAvailableAcademicItemsWithUserOkTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();
    Integer excludedStudentId = 1;

    // ESPERADO
    PageModel<AcademicItem> pageEsperado =
        new PageModel<>(List.of(crearAcademicItem(2, "Calculadora")), 1, 1, 1, 10, 0);

    // MOCKS
    when(academicItemStorage.selectAvailableAcademicItems(
            pageableInput, searchCriteria, excludedStudentId))
        .thenReturn(pageEsperado);

    // EJECUCIÓN
    PageModel<AcademicItem> res =
        selectAvailableAcademicItemsUseCaseImpl.selectAvailableAcademicItems(
            pageableInput, searchCriteria, excludedStudentId);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(1, res.getContent().size());
          assertSame(pageEsperado, res);
        });
    verify(academicItemStorage)
        .selectAvailableAcademicItems(pageableInput, searchCriteria, excludedStudentId);
  }

  @Test
  @DisplayName("Test caso de uso selectAvailableAcademicItems Ok (visitante)")
  void selectAvailableAcademicItemsAnonymousOkTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "UNSORTED");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();

    // ESPERADO
    PageModel<AcademicItem> pageEsperado =
        new PageModel<>(
            List.of(
                crearAcademicItem(1, "Libro de Matemáticas"), crearAcademicItem(2, "Calculadora")),
            2,
            1,
            2,
            10,
            0);

    // MOCKS
    when(academicItemStorage.selectAvailableAcademicItems(pageableInput, searchCriteria, null))
        .thenReturn(pageEsperado);

    // EJECUCIÓN
    PageModel<AcademicItem> res =
        selectAvailableAcademicItemsUseCaseImpl.selectAvailableAcademicItems(
            pageableInput, searchCriteria, null);

    // VALIDACIONES
    assertEquals(pageEsperado, res);
    verify(academicItemStorage).selectAvailableAcademicItems(pageableInput, searchCriteria, null);
  }

  @Test
  @DisplayName("Test caso de uso selectAvailableAcademicItems Ko")
  void selectAvailableAcademicItemsKoTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "inexistente: ASC");
    AcademicItemSearchCriteria searchCriteria = new AcademicItemSearchCriteria();

    // MOCKS
    when(academicItemStorage.selectAvailableAcademicItems(pageableInput, searchCriteria, 1))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                selectAvailableAcademicItemsUseCaseImpl.selectAvailableAcademicItems(
                    pageableInput, searchCriteria, 1));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
  }
}
