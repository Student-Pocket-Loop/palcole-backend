package org.vedruna.palcole.domain.model.enums;

/**
 * Estados de conservación en los que puede encontrarse un artículo académico.
 *
 * <p>Permite al comprador conocer el desgaste del artículo antes de adquirirlo.
 */
public enum ItemCondition {
  /** El artículo está sin usar y en su estado original. */
  NUEVO,

  /** El artículo está prácticamente sin uso y en muy buen estado. */
  COMO_NUEVO,

  /** El artículo presenta signos normales de uso. */
  USADO,

  /** El artículo presenta un deterioro notable que afecta a su uso o aspecto. */
  DETERIORADO
}
