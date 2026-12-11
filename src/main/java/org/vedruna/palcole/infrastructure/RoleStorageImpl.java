package org.vedruna.palcole.infrastructure;

import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.roles.RoleNotFoundException;
import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.RoleOutConverter;
import org.vedruna.palcole.persistance.model.RoleEntity;
import org.vedruna.palcole.persistance.repository.RoleRepository;

/**
 * Adaptador de salida de los roles. Implementa el puerto {@link RoleStorage} sobre el repositorio
 * JPA {@link RoleRepository} y el conversor {@link RoleOutConverter}.
 *
 * <p>Cachea las consultas de lectura y evita las entradas obsoletas invalidando las cachés
 * afectadas en cada operación de escritura.
 */
@Component
@AllArgsConstructor
public class RoleStorageImpl implements RoleStorage {

  /** Repositorio JPA de roles. */
  private final RoleRepository roleRepository;

  /** Conversor entre la entidad de persistencia y el modelo de dominio de rol. */
  private final RoleOutConverter roleOutConverter;

  /**
   * Recupera todos los roles de forma paginada. El resultado se cachea por página, tamaño y orden.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de roles de dominio con sus metadatos de paginación
   */
  @Override
  @Cacheable(
      value = "rolesPage",
      key = "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort")
  public PageModel<Role> selectAllRoles(PageableModel pageableModel) {
    Pageable pageable = roleOutConverter.toPageable(pageableModel);
    Page<RoleEntity> studentsPage = roleRepository.findAll(pageable);
    return roleOutConverter.toRolePageModel(studentsPage);
  }

  /**
   * Busca un rol por su identificador. El resultado se cachea por identificador.
   *
   * @param roleId identificador del rol
   * @return el rol de dominio encontrado
   * @throws RoleNotFoundException si no existe ningún rol con ese identificador
   */
  @Override
  @Cacheable(value = "roles", key = "#roleId")
  public Role findRoleById(Integer roleId) {
    RoleEntity roleEntity =
        roleRepository.findById(roleId).orElseThrow(() -> new RoleNotFoundException(roleId));
    return roleOutConverter.toDomain(roleEntity);
  }

  /**
   * Actualiza el nombre de un rol existente e invalida las cachés del rol y del listado.
   *
   * @param roleId identificador del rol a actualizar
   * @param newRole datos de dominio con el nuevo nombre
   * @return el rol actualizado convertido a dominio
   * @throws RoleNotFoundException si no existe ningún rol con ese identificador
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "roles", key = "#roleId"),
        @CacheEvict(value = "rolesPage", allEntries = true)
      })
  public Role updateRole(Integer roleId, Role newRole) {
    RoleEntity roleEntity =
        roleRepository.findById(roleId).orElseThrow(() -> new RoleNotFoundException(roleId));

    roleEntity.setName(newRole.getName());

    return roleOutConverter.toDomain(roleRepository.save(roleEntity));
  }

  /**
   * Crea un rol nuevo e invalida la caché del listado paginado.
   *
   * @param newRole datos de dominio del rol a crear
   * @return el rol persistido convertido a dominio
   */
  @Override
  @CacheEvict(value = "rolesPage", allEntries = true)
  public Role insertRole(Role newRole) {
    return roleOutConverter.toDomain(roleRepository.save(roleOutConverter.toEntity(newRole)));
  }

  /**
   * Elimina un rol existente e invalida las cachés del rol y del listado.
   *
   * @param roleId identificador del rol a eliminar
   * @throws RoleNotFoundException si no existe ningún rol con ese identificador
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "roles", key = "#roleId"),
        @CacheEvict(value = "rolesPage", allEntries = true)
      })
  public void deleteRole(Integer roleId) {
    if (!roleRepository.existsById(roleId)) {
      throw new RoleNotFoundException(roleId);
    }
    roleRepository.deleteById(roleId);
  }
}
