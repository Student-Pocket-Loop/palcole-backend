package org.vedruna.palcole.infrastructure.adapters.inbound.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.AcademicItemDTO;

/** DTO de salida con el perfil público de un usuario y sus artículos académicos activos. */
@Schema(description = "Perfil público de un usuario y sus artículos activos")
@Data
public class PublicUserProfileDTO {

  private Integer userId;
  private String username;
  private String educationalCenter;
  private List<AcademicItemDTO> activeItems;
}
