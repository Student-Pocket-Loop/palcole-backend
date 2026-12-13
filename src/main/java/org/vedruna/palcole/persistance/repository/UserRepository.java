package org.vedruna.palcole.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Repositorio JPA para la gestión de entidades {@link UserEntity}. */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {
  /**
   * Busca un usuario por su nombre de usuario.
   *
   * @param username nombre de usuario único.
   * @return un {@link Optional} con el usuario encontrado, o vacío si no existe.
   */
  Optional<UserEntity> findByUsername(String username);

  /**
   * Marca como bloqueada una cuenta existente.
   *
   * @param userId identificador de la cuenta que se bloquea
   */
  @Modifying
  @Transactional
  @Query("UPDATE UserEntity u SET u.isLocked = true WHERE u.userId = :userId")
  void lockAccountById(@Param("userId") Integer userId);

  /**
   * Cuenta los administradores disponibles (habilitados y no bloqueados) distintos del usuario
   * indicado. Se usa para impedir que se deshabilite, bloquee, degrade o elimine al último
   * administrador.
   */
  @Query(
      """
      SELECT COUNT(u)
      FROM UserEntity u
      WHERE UPPER(u.userRol.name) = UPPER(:roleName)
        AND u.isEnabled = true
        AND u.isLocked = false
        AND u.userId <> :userId
      """)
  long countAvailableAdminsExcluding(
      @Param("roleName") String roleName, @Param("userId") Integer userId);
}
