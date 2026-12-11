package org.vedruna.palcole.persistance.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.persistance.model.RoleEntity;

/** Repositorio JPA para la gestión de entidades {@link RoleEntity}. */
@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Integer> {
  /**
   * Busca un rol por su nombre.
   *
   * @param name nombre del rol a buscar.
   * @return un {@link Optional} con el rol encontrado, o vacío si no existe.
   */
  Optional<RoleEntity> findByName(String name);
}
