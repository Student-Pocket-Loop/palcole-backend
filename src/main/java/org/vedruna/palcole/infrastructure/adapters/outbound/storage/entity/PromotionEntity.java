package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Entidad JPA que representa una promoción publicada en la tabla {@code promotions}. */
@Data
@Entity
@Table(name = "promotions")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PromotionEntity {

  /** Identificador de la promoción asociada. */
  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "promotion_id")
  Integer promotionId;

  /** Categoría que agrupa el recurso dentro del catálogo. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "category_id", referencedColumnName = "category_id", nullable = false)
  CategoryEntity category;

  /** Título visible del recurso en el catálogo. */
  @Column(name = "title", nullable = false, length = 150)
  String title;

  /** Descripción que acompaña a la publicación en el catálogo. */
  @Column(name = "description", columnDefinition = "TEXT")
  String description;

  /** Precio antes de aplicar la promoción. */
  @Column(name = "original_price", nullable = false, precision = 8, scale = 2)
  BigDecimal originalPrice;

  /** Precio final con el descuento aplicado. */
  @Column(name = "discount_price", nullable = false, precision = 8, scale = 2)
  BigDecimal discountPrice;

  /** Porcentaje de descuento sobre el precio original. */
  @Column(name = "discount_percentage", nullable = false)
  Integer discountPercentage;

  /** Código utilizado para canjear la promoción, si se ha definido. */
  @Column(name = "promo_code", length = 50)
  String promoCode;

  /** Primer día de vigencia de la promoción. */
  @Column(name = "start_date", nullable = false)
  LocalDate startDate;

  /** Último día de vigencia de la promoción. */
  @Column(name = "end_date", nullable = false)
  LocalDate endDate;

  // Lado inverso de la relación N:M (la tabla puente favorite_promotions la declara el lado dueño)
  /** Cuentas que han guardado este recurso como favorito. */
  @ManyToMany(mappedBy = "favoritePromotions")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  Set<UserEntity> favoritedBy;
}
