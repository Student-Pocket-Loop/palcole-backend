package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.ports.inbound.user.SelectPublicUserProfileUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.AcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.PublicUserProfileDTO;

/**
 * Tests unitarios de {@link PublicUserController}, controlador REST para la consulta del perfil
 * público de usuarios.
 */
@ExtendWith(MockitoExtension.class)
class PublicUserControllerTest {

  @Mock private SelectPublicUserProfileUseCase selectPublicUserProfileUseCase;

  @Mock private AcademicItemInConverter academicItemInConverter;

  @InjectMocks private PublicUserController publicUserController;

  /**
   * Comprueba que la respuesta incluye únicamente los campos públicos del perfil y los artículos
   * activos del usuario.
   */
  @Test
  void returnsOnlyPublicProfileFieldsAndActiveItems() {
    AcademicItem item = new AcademicItem();
    item.setItemId(10);
    item.setTitle("Libro de matemáticas");
    AcademicItemDTO itemDto = new AcademicItemDTO();
    itemDto.setItemId(10);
    itemDto.setTitle("Libro de matemáticas");
    PublicUserProfile profile =
        new PublicUserProfile(2, "manuel", "Santa Joaquina de Vedruna", List.of(item));
    when(selectPublicUserProfileUseCase.selectPublicUserProfile(2)).thenReturn(profile);
    when(academicItemInConverter.toDto(item)).thenReturn(itemDto);

    ResponseEntity<PublicUserProfileDTO> response = publicUserController.getPublicUserProfile(2);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(2, response.getBody().getUserId());
    assertEquals("manuel", response.getBody().getUsername());
    assertEquals("Santa Joaquina de Vedruna", response.getBody().getEducationalCenter());
    assertEquals(List.of(itemDto), response.getBody().getActiveItems());
    verify(selectPublicUserProfileUseCase).selectPublicUserProfile(2);
    verify(academicItemInConverter).toDto(item);
  }

  /**
   * Comprueba que devuelve una lista vacía de artículos cuando el usuario no tiene anuncios
   * activos.
   */
  @Test
  void returnsEmptyItemListWhenUserHasNoActiveItems() {
    when(selectPublicUserProfileUseCase.selectPublicUserProfile(5))
        .thenReturn(new PublicUserProfile(5, "lucia", null, List.of()));

    ResponseEntity<PublicUserProfileDTO> response = publicUserController.getPublicUserProfile(5);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(5, response.getBody().getUserId());
    assertNotNull(response.getBody().getActiveItems());
    assertEquals(List.of(), response.getBody().getActiveItems());
  }
}
