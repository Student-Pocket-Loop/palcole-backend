package org.vedruna.palcole.infrastructure.adapters.inbound.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.AcademicItemDTO;

/** DTO de salida con el perfil público de un usuario y sus artículos académicos activos. */
@Schema(description = "Perfil público de un usuario y sus artículos activos")
@Data
public class PublicUserProfileDTO {

  /** Identificador de la cuenta vinculada al recurso. */
  private Integer userId;

  /** Nombre que identifica a la cuenta al iniciar sesión. */
  private String username;

  /** Centro educativo al que pertenece la cuenta. */
  private String educationalCenter;

  /** Artículos del usuario que se muestran en su perfil público. */
  private List<AcademicItemDTO> activeItems;
}
