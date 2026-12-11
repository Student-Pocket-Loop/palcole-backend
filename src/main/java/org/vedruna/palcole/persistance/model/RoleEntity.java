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

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "role_id")
  Integer userId;

  @Column(name = "name")
  String name;

  @OneToMany(mappedBy = "userRol")
  List<UserEntity> users;
}
