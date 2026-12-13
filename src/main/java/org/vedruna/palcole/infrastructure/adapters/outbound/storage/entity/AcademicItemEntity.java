package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.vedruna.palcole.domain.model.enums.ItemCondition;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ItemConditionConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ListingTypeConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.SaleStatusConverter;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Entidad JPA que representa un artículo académico publicado en la tabla {@code academic_items}.
 */
@Data
@Entity
@Table(name = "academic_items")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AcademicItemEntity {

  /** Identificador del artículo asociado. */
  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "item_id")
  Integer itemId;

  /** Cuenta del estudiante propietario de la publicación. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "student_id", referencedColumnName = "user_id", nullable = false)
  UserEntity student;

  /** Categoría que agrupa el recurso dentro del catálogo. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "category_id", referencedColumnName = "category_id", nullable = false)
  CategoryEntity category;

  /** Título visible del recurso en el catálogo. */
  @Column(name = "title", nullable = false, length = 150)
  String title;

  /** Descripción que acompaña a la publicación en el catálogo. */
  @Column(name = "description", nullable = false, columnDefinition = "TEXT")
  String description;

  /** Importe de venta anunciado para el artículo. */
  @Column(name = "price", precision = 8, scale = 2)
  BigDecimal price;

  /** Estado de conservación declarado para el artículo. */
  @Convert(converter = ItemConditionConverter.class)
  @Column(
      name = "item_condition",
      nullable = false,
      columnDefinition = "enum('nuevo','como_nuevo','usado','deteriorado')")
  ItemCondition itemCondition;

  /** Modalidad de publicación del artículo. */
  @Convert(converter = ListingTypeConverter.class)
  @Column(
      name = "listing_type",
      nullable = false,
      columnDefinition = "enum('venta','intercambio','regalo')")
  ListingType listingType;

  /** Disponibilidad del artículo para el mercadillo. */
  @Convert(converter = SaleStatusConverter.class)
  @Column(
      name = "sale_status",
      nullable = false,
      columnDefinition = "enum('disponible','reservado','entregado')")
  SaleStatus saleStatus;

  /** Fecha y hora en que se publicó el artículo. */
  @Column(name = "published_at")
  LocalDateTime publishedAt;

  /** Imágenes asociadas al artículo en el catálogo. */
  @OneToMany(mappedBy = "academicItem")
  @OrderBy("position ASC")
  @OnDelete(action = OnDeleteAction.CASCADE)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  List<AcademicItemImageEntity> images;

  // La FK conversations.item_id es ON DELETE CASCADE: lo hace la base de datos
  /** Conversaciones abiertas para este artículo. */
  @OneToMany(mappedBy = "item")
  @OnDelete(action = OnDeleteAction.CASCADE)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  List<ConversationEntity> conversations;

  // Lado inverso de la relación N:M (la tabla puente favorite_items la declara el lado dueño)
  /** Cuentas que han guardado este recurso como favorito. */
  @ManyToMany(mappedBy = "favoriteItems")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  Set<UserEntity> favoritedBy;
}
