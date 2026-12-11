package org.vedruna.palcole.domain.model.enums;

/**
 * Tipos de publicación disponibles para un artículo académico.
 *
 * <p>Determina la modalidad con la que el propietario cede el artículo a otro usuario.
 */
public enum ListingType {
  /** El artículo se ofrece a cambio de un precio. */
  VENTA,

  /** El artículo se ofrece a cambio de otro artículo. */
  INTERCAMBIO,

  /** El artículo se cede de forma gratuita. */
  REGALO
}
