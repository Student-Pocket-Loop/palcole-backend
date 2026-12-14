USE palcole;

/*
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE palcole.reviews;
TRUNCATE TABLE palcole.academic_item_images;
TRUNCATE TABLE palcole.users;
TRUNCATE TABLE palcole.roles;
TRUNCATE TABLE palcole.promotions;
TRUNCATE TABLE palcole.marketplace_transactions;
TRUNCATE TABLE palcole.messages;
TRUNCATE TABLE palcole.favorite_promotions;
TRUNCATE TABLE palcole.favorite_items;
TRUNCATE TABLE palcole.conversations;
TRUNCATE TABLE palcole.categories;
TRUNCATE TABLE palcole.academic_items;

SET FOREIGN_KEY_CHECKS = 1;
*/

-- 1. ROLES
INSERT INTO roles (role_id, name) VALUES
  (1, 'ADMIN'),
  (2, 'USER');

-- 2. USERS
INSERT INTO users
  (user_id, roles_role_id, username, email, password, educational_center,
   create_date, account_expiration_date, is_locked, credentials_expiration_date, is_enabled)
VALUES
  (1, 1, 'joaquin', 'admin@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-01', '2999-12-31', 0, '2999-12-31', 1),
  (2, 2, 'manuel', 'manuel@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-01', '2999-12-31', 0, '2999-12-31', 1),
  (3, 2, 'lucia', 'lucia@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-01', '2999-12-31', 0, '2999-12-31', 1),
  (4, 2, 'carlos', 'carlos@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-02', '2999-12-31', 0, '2999-12-31', 1),
  (5, 2, 'elena', 'elena@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-03', '2999-12-31', 0, '2999-12-31', 1),
  (6, 2, 'javier', 'javier@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-04', '2999-12-31', 0, '2999-12-31', 1),
  (7, 2, 'sofia', 'sofia@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-01', '2999-12-31', 0, '2999-12-31', 1),
  (8, 2, 'pablo', 'pablo@localhost.es',
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa.',
   'Santa Joaquina de Vedruna', '2026-09-05', '2999-12-31', 1, '2999-12-31', 1);

-- 3. CATEGORIES
INSERT INTO categories (category_id, name) VALUES
  (1, 'Libros'),
  (2, 'Apuntes'),
  (3, 'Material de papelería'),
  (4, 'Tecnología'),
  (5, 'Uniformes y ropa deportiva'),
  (6, 'Material de dibujo técnico'),
  (7, 'Instrumentos musicales');

-- 4. PROMOTIONS (Cada promoción con una fecha de caducidad distinta)
INSERT INTO promotions
  (promotion_id, category_id, title, description, original_price, discount_price,
   discount_percentage, promo_code, start_date, end_date)
VALUES
  (1, 3, 'Vuelta al cole en papelería', 'Descuento en material escolar',
   20.00, 15.00, 25, 'VUELTA25', '2026-09-01', '2026-09-30'),
  (2, 4, 'Calculadoras científicas', 'Descuento para estudiantes',
   30.00, 24.00, 20, NULL, '2026-09-01', '2026-12-31'),
  (3, 3, 'Mochilas escolares', 'Descuento en mochilas',
   50.00, 40.00, 20, 'MOCHI20', '2026-09-01', '2026-10-15'),
  (4, 1, 'Libros de texto', 'Descuento en libros de ciclos formativos',
   100.00, 70.00, 30, 'LIBROS30', '2026-09-01', '2026-11-30'),
  (5, 5, 'Chándal oficial del centro', 'Pack completo de chaqueta y pantalón deportivo',
   45.00, 36.00, 20, 'DEPORTE20', '2026-09-01', '2026-10-31'),
  (6, 6, 'Maletín de dibujo técnico', 'Incluye escuadra, cartabón, compás y escalímetro',
   35.00, 24.50, 30, 'DIBUJO30', '2026-09-10', '2026-11-15'),
  (7, 4, 'Ratón inalámbrico ergonómico', 'Ideal para clases de informática y portátiles',
   18.00, 12.60, 30, 'TECH30', '2026-11-01', '2026-12-20'),
  (8, 2, 'Pack de encuadernación y fotocopias', 'Bono de 200 copias e impresión a color',
   15.00, 10.50, 30, 'COPIAS30', '2026-12-01', '2027-02-28');

-- 5. ACADEMIC_ITEMS
INSERT INTO academic_items
  (item_id, student_id, category_id, title, description, price,
   item_condition, listing_type, sale_status)
VALUES
  (1, 2, 1, 'Libro de Programación', 'Apenas usado, sin subrayados',
   12.50, 'como_nuevo', 'venta', 'disponible'),
  (2, 3, 4, 'Calculadora científica', 'Funciona perfectamente',
   10.00, 'usado', 'venta', 'reservado'),
  (3, 2, 2, 'Apuntes de Bases de Datos', 'Resumen completo del curso',
   4.50, 'usado', 'venta', 'disponible'),
  (4, 3, 3, 'Estuche completo', 'Incluye bolígrafos, subrayadores y tipex sin estrenar',
   6.00, 'nuevo', 'venta', 'disponible'),
  (5, 1, 1, 'Diccionario de inglés', 'Algo deteriorado en la portada',
   3.00, 'deteriorado', 'venta', 'entregado'),
  (6, 4, 5, 'Sudadera uniforme talla M', 'En muy buen estado, usada un trimestre',
   15.00, 'como_nuevo', 'venta', 'disponible'),
  (7, 5, 6, 'Compás profesional Staedtler', 'Con caja original y minas de repuesto',
   8.00, 'como_nuevo', 'venta', 'entregado'),
  (8, 6, 7, 'Flauta dulce escolar Yamaha', 'Desinfectada y con funda de tela',
   5.50, 'usado', 'venta', 'disponible'),
  (9, 4, 1, 'Libro de Sistemas Operativos', 'Edición 2025, en buen estado sin anotaciones',
   11.00, 'usado', 'venta', 'reservado'),
  (10, 5, 4, 'Memoria USB 64GB Kingston', 'Sin abrir, en su blíster original',
   7.50, 'nuevo', 'venta', 'disponible'),
  (11, 6, 2, 'Esquemas de Historia de España', 'Todos los temas de Selectividad resumidos a mano',
   5.00, 'como_nuevo', 'venta', 'disponible'),
  (12, 3, 1, 'Novela La Casa de Bernarda Alba', 'Lectura obligatoria de Lengua, con anotaciones a lápiz',
   4.00, 'usado', 'venta', 'entregado');

-- 5B. ACADEMIC_ITEM_IMAGES
INSERT INTO academic_item_images
  (image_id, item_id, cloudinary_public_id, image_url, image_position)
VALUES
  (1, 1, 'palcole/items/libro_prog_1', 'https://images.unsplash.com/photo-1532012197267-da84d127e765?auto=format&fit=crop&w=800&q=80', 1),
  (2, 1, 'palcole/items/libro_prog_2', 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80', 2),
  (3, 2, 'palcole/items/calc_1', 'https://images.unsplash.com/photo-1587145820266-a5951ee6f620?auto=format&fit=crop&w=800&q=80', 1),
  (4, 3, 'palcole/items/apuntes_bd_1', 'https://images.unsplash.com/photo-1517842645767-c639042777db?auto=format&fit=crop&w=800&q=80', 1),
  (5, 4, 'palcole/items/estuche_1', 'https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=800&q=80', 1),
  (6, 5, 'palcole/items/diccionario_1', 'https://images.unsplash.com/photo-1589998059171-988d887df646?auto=format&fit=crop&w=800&q=80', 1),
  (7, 6, 'palcole/items/sudadera_1', 'https://images.unsplash.com/photo-1556821840-3a63f95609a7?auto=format&fit=crop&w=800&q=80', 1),
  (8, 6, 'palcole/items/sudadera_2', 'https://images.unsplash.com/photo-1578587018452-892bacefd3f2?auto=format&fit=crop&w=800&q=80', 2),
  (9, 7, 'palcole/items/compas_1', 'https://images.unsplash.com/photo-1503387762-592deb58ef4e?auto=format&fit=crop&w=800&q=80', 1),
  (10, 8, 'palcole/items/flauta_1', 'https://images.unsplash.com/photo-1511192336575-5a79af67a629?auto=format&fit=crop&w=800&q=80', 1),
  (11, 9, 'palcole/items/libro_so_1', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80', 1),
  (12, 10, 'palcole/items/usb_1', 'https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?auto=format&fit=crop&w=800&q=80', 1),
  (13, 11, 'palcole/items/esquemas_historia_1', 'https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=800&q=80', 1),
  (14, 12, 'palcole/items/bernarda_alba_1', 'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=800&q=80', 1);

-- 6. MARKETPLACE TRANSACTIONS
INSERT INTO marketplace_transactions
  (transaction_id, item_id, buyer_id, seller_id, amount, status, created_at, completed_at, cancelled_at)
VALUES
  (1, 2, 2, 3, 10.00, 'RESERVADO', CURRENT_TIMESTAMP, NULL, NULL),
  (2, 5, 2, 1, 3.00, 'COMPLETADO', '2026-09-10 12:00:00', '2026-09-10 12:30:00', NULL),
  (3, 7, 4, 5, 8.00, 'COMPLETADO', '2026-09-12 10:15:00', '2026-09-12 11:00:00', NULL),
  (4, 12, 6, 3, 4.00, 'COMPLETADO', '2026-09-14 09:30:00', '2026-09-14 14:15:00', NULL),
  (5, 9, 2, 4, 11.00, 'RESERVADO', '2026-09-15 16:00:00', NULL, NULL),
  (6, 1, 5, 2, 12.50, 'CANCELADO', '2026-09-08 11:00:00', NULL, '2026-09-09 09:00:00');

-- 6B. REVIEWS
INSERT INTO reviews
  (review_id, transaction_id, item_id, reviewer_id, reviewee_id, rating, review_comment, created_at, deleted_at)
VALUES
  (1, 2, 5, 2, 1, 5, 'Entrega súper rápida en el recreo y el diccionario cumple su función.', '2026-09-10 13:00:00', NULL),
  (2, 2, 5, 1, 2, 5, 'Comprador puntual y muy amable.', '2026-09-10 13:15:00', NULL),
  (3, 3, 7, 4, 5, 5, 'El compás está impecable, como nuevo.', '2026-09-12 15:20:00', NULL),
  (4, 4, 12, 6, 3, 4, 'Buen trato y el libro está muy bien cuidado.', '2026-09-14 18:00:00', NULL);

-- 7. FAVORITE_ITEMS
INSERT INTO favorite_items (user_id, item_id) VALUES
  (2, 2),
  (2, 4),
  (3, 1),
  (3, 3),
  (4, 1),
  (4, 10),
  (5, 6),
  (5, 11),
  (6, 6),
  (6, 10);

-- 8. FAVORITE_PROMOTIONS
INSERT INTO favorite_promotions (user_id, promotion_id) VALUES
  (2, 1),
  (2, 2),
  (3, 3),
  (4, 4),
  (4, 7),
  (5, 5),
  (5, 6),
  (6, 8);

-- 9. CONVERSATIONS (buyer_id es quien pregunta por el artículo de otro usuario)
INSERT INTO conversations (conversation_id, item_id, buyer_id) VALUES
  (1, 1, 3),   -- lucia pregunta por el libro de manuel
  (2, 2, 2),   -- manuel pregunta por la calculadora de lucia
  (3, 3, 3),   -- lucia pregunta por los apuntes de manuel
  (4, 6, 5),   -- elena pregunta por la sudadera de carlos
  (5, 7, 4),   -- carlos pregunta por el compás de elena
  (6, 9, 2),   -- manuel pregunta por el libro de sistemas operativos de carlos
  (7, 10, 6);  -- javier pregunta por la memoria USB de elena

-- 10. MESSAGES
INSERT INTO messages (conversation_id, sender_id, content) VALUES
  (1, 3, 'Hola, ¿sigue disponible el libro?'),
  (1, 2, 'Sí, lo tengo en clase los martes.'),
  (1, 3, 'Perfecto, el martes te lo compro.'),
  (2, 2, 'Hola, ¿podrías bajarme el precio de la calculadora?'),
  (2, 3, 'Te la dejo en 9 euros.'),
  (3, 3, '¿Me pasas los apuntes en papel o en PDF?'),
  (3, 2, 'Son en papel, encuadernados con espiral. Te los doy mañana.'),
  (4, 5, 'Hola Carlos, ¿la sudadera da mucha talla?'),
  (4, 4, 'Es una M estándar, si quieres te la llevo mañana para que la veas.'),
  (5, 4, 'Me interesa el compás para dibujo técnico, ¿nos vemos en el patio?'),
  (5, 5, 'Genial, a las 11:30 en la cafetería.'),
  (6, 2, 'Me interesa el libro de Sistemas Operativos, ¿lo tienes disponible para comprarlo?'),
  (6, 4, 'Sí, te lo reservo en la app y mañana te lo llevo.'),
  (7, 6, 'Buenas, ¿el USB es 3.0?'),
  (7, 5, 'Sí, es USB 3.2 Gen 1, va muy rápido.');