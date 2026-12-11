package org.vedruna.palcole.infrastructure;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.ports.outbound.PublicUserProfileStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Adaptador de salida del perfil público de usuario. Implementa el puerto {@link
 * PublicUserProfileStorage} combinando datos del usuario y sus artículos académicos publicados.
 *
 * <p>Expone únicamente información pública: identificador, nombre, centro educativo y artículos
 * activos (todos los que no estén en estado {@link SaleStatus#ENTREGADO}).
 */
@Component
@AllArgsConstructor
public class PublicUserProfileStorageImpl implements PublicUserProfileStorage {

  /** Repositorio JPA de usuarios. */
  private final UserRepository userRepository;

  /** Repositorio JPA de artículos académicos. */
  private final AcademicItemRepository academicItemRepository;

  /** Conversor entre entidades de artículo académico y modelos de dominio. */
  private final AcademicItemOutConverter academicItemOutConverter;

  /**
   * Construye el perfil público de un usuario.
   *
   * <p>Recupera el usuario y sus artículos no entregados, ordenados por fecha de publicación
   * descendente, y los convierte al modelo de dominio. La operación es de solo lectura.
   *
   * @param userId identificador del usuario
   * @return el perfil público con el nombre, centro educativo y artículos activos del usuario
   * @throws UserNotFoundException si el usuario no existe
   */
  @Override
  @Transactional(readOnly = true)
  public PublicUserProfile findPublicUserProfile(Integer userId) {
    UserEntity user =
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

    List<AcademicItem> activeItems =
        academicItemRepository
            .findAllByStudent_UserIdAndSaleStatusNotOrderByPublishedAtDesc(
                userId, SaleStatus.ENTREGADO)
            .stream()
            .map(academicItemOutConverter::toDomain)
            .toList();

    return new PublicUserProfile(
        user.getUserId(), user.getUsername(), user.getEducationalCenter(), activeItems);
  }
}
