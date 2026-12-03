package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;
import org.vedruna.palcole.persistance.model.UserEntity;

@Data
@Entity
@Table(
    name = "denuncias",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_denuncias_denunciante_articulo",
            columnNames = {"denunciante_id", "articulo_id"}))
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DenunciaEntity {

  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "denuncia_id")
  Integer denunciaId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "denunciante_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  UserEntity denunciante;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "articulo_id", referencedColumnName = "item_id", nullable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  AcademicItemEntity articulo;

  @Enumerated(EnumType.STRING)
  @Column(name = "motivo", nullable = false, length = 40)
  MotivoDenuncia motivo;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  String descripcion;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 20)
  EstadoDenuncia estado = EstadoDenuncia.PENDIENTE;

  @Column(name = "nota_administrador", columnDefinition = "TEXT")
  String notaAdministrador;

  @Column(name = "fecha_creacion", nullable = false)
  LocalDateTime fechaCreacion;

  @Column(name = "fecha_actualizacion", nullable = false)
  LocalDateTime fechaActualizacion;

  @PrePersist
  void alCrear() {
    LocalDateTime ahora = LocalDateTime.now();
    fechaCreacion = ahora;
    fechaActualizacion = ahora;
    if (estado == null) {
      estado = EstadoDenuncia.PENDIENTE;
    }
  }

  @PreUpdate
  void alActualizar() {
    fechaActualizacion = LocalDateTime.now();
  }
}
