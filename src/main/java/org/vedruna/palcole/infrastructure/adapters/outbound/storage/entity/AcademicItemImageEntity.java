package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Entidad JPA que representa una imagen asociada a un artículo académico en la tabla {@code
 * academic_item_images}.
 */
@Data
@Entity
@Table(
    name = "academic_item_images",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_academic_item_image_position",
            columnNames = {"item_id", "image_position"}))
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AcademicItemImageEntity {

  /** Identificador de la imagen del artículo. */
  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "image_id")
  Integer imageId;

  /** Artículo al que pertenece esta imagen. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "item_id", nullable = false)
  @ToString.Exclude
  AcademicItemEntity academicItem;

  /** Referencia que permite localizar la imagen dentro de Cloudinary. */
  @Column(name = "cloudinary_public_id", length = 255, unique = true)
  String cloudinaryPublicId;

  /** URL pública de la imagen que consume el cliente. */
  @Column(name = "image_url", nullable = false, length = 2048)
  String imageUrl;

  /** Posición de la imagen dentro de la galería del artículo. */
  @Column(name = "image_position", nullable = false)
  Integer position;
}
