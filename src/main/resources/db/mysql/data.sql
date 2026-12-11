USE palcole;

-- Datos de demostración para una base recién creada con schema.sql.
-- Los usuarios de ejemplo utilizan la contraseña Abcd1234.
-- Las imágenes son URLs públicas de Unsplash; no se suben a Cloudinary.

INSERT INTO roles (role_id, name) VALUES
  (1, 'ADMIN'),
  (2, 'USER');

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
   '$2a$10$bOY/2//tFFoJwliab9gyHubB6kFEdhIS9SIFS4aeOcVqj3ZFQZVa. ',
   'Santa Joaquina de Vedruna', '2026-09-01', '2999-12-31', 0, '2999-12-31', 1);

INSERT INTO categories (category_id, name) VALUES
  (1, 'Libros'),
  (2, 'Apuntes'),
  (3, 'Material de papelería'),
  (4, 'Tecnología'),
  (5, 'Mochilas y estuches');

INSERT INTO promotions
  (promotion_id, category_id, title, description, original_price, discount_price,
   discount_percentage, promo_code, start_date, end_date)
VALUES
  (1, 3, 'Descuento en papelería', 'Oferta de cuadernos y material para clase',
   20.00, 15.00, 25, 'PAPEL25', '2026-10-01', '2027-12-31'),
  (2, 4, 'Tecnología para estudiar', 'Descuento en accesorios tecnológicos',
   50.00, 40.00, 20, 'ESTUDIO20', '2026-10-01', '2027-12-31'),
  (3, 5, 'Prepara tu mochila', 'Oferta en mochilas y estuches',
   40.00, 30.00, 25, 'MOCHILA25', '2026-10-01', '2027-12-31'),
  (4, 1, 'Lecturas de curso', 'Descuento en libros seleccionados',
   30.00, 24.00, 20, 'LECTURA20', '2026-10-01', '2027-12-31'),
  (5, 2, 'Apuntes y material', 'Oferta para preparar los exámenes',
   10.00, 8.00, 20, NULL, '2026-10-01', '2027-12-31');

INSERT INTO academic_items
  (item_id, student_id, category_id, title, description, price,
   item_condition, listing_type, sale_status, published_at)
VALUES
  (1, 2, 1, 'Libro de programación', 'Libro en buen estado, con pocas marcas de uso.',
   12.50, 'como_nuevo', 'venta', 'entregado', '2026-10-10 10:00:00'),
  (2, 3, 4, 'Calculadora científica', 'Calculadora funcional, incluye tapa protectora.',
   10.00, 'usado', 'venta', 'reservado', '2026-10-12 11:30:00'),
  (3, 2, 2, 'Apuntes de bases de datos', 'Apuntes ordenados y completos del curso.',
   0.00, 'como_nuevo', 'regalo', 'entregado', '2026-10-15 12:15:00'),
  (4, 3, 5, 'Mochila azul', 'Mochila escolar con varios compartimentos.',
   18.00, 'usado', 'venta', 'reservado', '2026-10-18 15:45:00'),
  (5, 2, 1, 'Diccionario de inglés', 'Diccionario de bolsillo, páginas en buen estado.',
   3.00, 'usado', 'venta', 'entregado', '2026-10-20 09:20:00');

INSERT INTO academic_item_images
  (image_id, item_id, cloudinary_public_id, image_url, image_position)
VALUES
  (1, 1, NULL, 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=800&q=80', 0),
  (2, 1, NULL, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80', 1),
  (3, 2, NULL, 'https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=800&q=80', 0),
  (4, 2, NULL, 'https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=800&q=80', 1),
  (5, 3, NULL, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80', 0),
  (6, 3, NULL, 'https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=800&q=80', 1),
  (7, 4, NULL, 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80', 0),
  (8, 4, NULL, 'https://images.unsplash.com/photo-1498050108023-c5249f4df085?auto=format&fit=crop&w=800&q=80', 1),
  (9, 5, NULL, 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=800&q=80', 0),
  (10, 5, NULL, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80', 1);

INSERT INTO marketplace_transactions
  (transaction_id, item_id, buyer_id, seller_id, amount, status, created_at, completed_at)
VALUES
  (1, 1, 3, 2, 12.50, 'COMPLETADO', '2026-10-21 10:00:00', '2026-10-22 12:00:00'),
  (2, 2, 2, 3, 10.00, 'RESERVADO', '2026-10-22 11:00:00', NULL),
  (3, 3, 3, 2, 0.00, 'COMPLETADO', '2026-10-23 09:00:00', '2026-10-24 13:30:00'),
  (4, 4, 2, 3, 18.00, 'RESERVADO', '2026-10-24 14:15:00', NULL),
  (5, 5, 1, 2, 3.00, 'COMPLETADO', '2026-10-25 16:00:00', '2026-10-26 10:30:00');

INSERT INTO reviews
  (review_id, transaction_id, reviewer_id, reviewee_id, rating, review_comment, created_at)
VALUES
  (1, 1, 3, 2, 5, 'Entrega rápida y el libro estaba tal como se describía.', '2026-10-22 12:15:00'),
  (2, 1, 2, 3, 5, 'Compradora puntual y muy amable.', '2026-10-22 12:20:00'),
  (3, 3, 3, 2, 5, 'Apuntes muy completos, muchas gracias.', '2026-10-24 13:45:00'),
  (4, 3, 2, 3, 4, 'Todo correcto y comunicación fácil.', '2026-10-24 14:00:00'),
  (5, 5, 1, 2, 5, 'Diccionario en buen estado y entrega acordada.', '2026-10-26 10:45:00');

INSERT INTO favorite_items (user_id, item_id) VALUES
  (1, 2),
  (2, 3),
  (3, 4),
  (1, 5),
  (2, 1);

INSERT INTO favorite_promotions (user_id, promotion_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3),
  (1, 4),
  (2, 5);

INSERT INTO conversations (conversation_id, item_id, buyer_id, started_at) VALUES
  (1, 1, 3, '2026-10-19 09:00:00'),
  (2, 2, 2, '2026-10-20 10:30:00'),
  (3, 3, 3, '2026-10-21 11:45:00'),
  (4, 4, 2, '2026-10-22 13:00:00'),
  (5, 5, 1, '2026-10-23 15:15:00');

INSERT INTO messages (message_id, conversation_id, sender_id, content, sent_at) VALUES
  (1, 1, 3, 'Hola, ¿sigue disponible el libro?', '2026-10-19 09:01:00'),
  (2, 1, 2, 'Sí, está disponible. Podemos quedar en el centro.', '2026-10-19 09:05:00'),
  (3, 2, 2, '¿La calculadora funciona correctamente?', '2026-10-20 10:31:00'),
  (4, 2, 3, 'Sí, funciona y puedo enseñártela antes.', '2026-10-20 10:40:00'),
  (5, 3, 3, '¿Los apuntes incluyen todos los temas?', '2026-10-21 11:46:00'),
  (6, 3, 2, 'Sí, están completos y ordenados por tema.', '2026-10-21 11:52:00'),
  (7, 4, 2, '¿Podrías enseñarme una foto del interior?', '2026-10-22 13:02:00'),
  (8, 4, 3, 'Claro, te la envío esta tarde.', '2026-10-22 13:10:00'),
  (9, 5, 1, '¿Podemos quedar mañana para la entrega?', '2026-10-23 15:16:00'),
  (10, 5, 2, 'Sí, a la salida de clase me viene bien.', '2026-10-23 15:22:00');
