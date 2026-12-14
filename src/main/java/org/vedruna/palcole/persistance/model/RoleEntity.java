package org.vedruna.palcole.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import lombok.Data;

/** Entidad JPA que representa un rol de usuario en la tabla {@code roles}. */
@Data
@Entity
@Table(name = "roles")
public class RoleEntity {

  /** Identificador persistente del rol, expuesto como roleId en el DTO. */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "role_id")
  Integer userId;

  /** Nombre del rol de autorización. */
  @Column(name = "name")
  String name;

  /** Cuentas que tienen asignado este rol. */
  @OneToMany(mappedBy = "userRol")
  List<UserEntity> users;
}
