package org.vedruna.palcole.application.User;

import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.ports.inbound.user.SelectPublicUserProfileUseCase;
import org.vedruna.palcole.domain.ports.outbound.PublicUserProfileStorage;

/**
 * Implementación del caso de uso {@link SelectPublicUserProfileUseCase}.
 *
 * <p>Servicio de aplicación que obtiene la vista pública del perfil de un usuario, es decir, solo
 * los datos expuestos a terceros. La consulta se delega en el puerto de salida {@link
 * PublicUserProfileStorage} dentro de una transacción de solo lectura.
 */
public class SelectPublicUserProfileUseCaseImpl implements SelectPublicUserProfileUseCase {

  /** Puerto de salida para la consulta de perfiles públicos de usuario. */
  private final PublicUserProfileStorage publicUserProfileStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param publicUserProfileStorage puerto de salida para la consulta de perfiles públicos
   */
  public SelectPublicUserProfileUseCaseImpl(PublicUserProfileStorage publicUserProfileStorage) {
    this.publicUserProfileStorage = publicUserProfileStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Se ejecuta en una transacción de solo lectura y delega en {@link
   * PublicUserProfileStorage#findPublicUserProfile(Integer)}.
   *
   * @param userId identificador del usuario cuyo perfil público se consulta
   * @return el perfil público del usuario
   */
  @Override
  @Transactional(readOnly = true)
  public PublicUserProfile selectPublicUserProfile(Integer userId) {
    return publicUserProfileStorage.findPublicUserProfile(userId);
  }
}
