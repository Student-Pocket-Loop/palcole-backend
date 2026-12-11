package org.vedruna.palcole.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.persistance.model.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {
  Optional<UserEntity> findByUsername(String username);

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
