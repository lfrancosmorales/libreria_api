-- == AUTHORS (10 records) ==
INSERT INTO authors (id, name, nationality, birth_year) VALUES (1, 'Gabriel Garcia Marquez', 'Colombian', 1927) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (2, 'Jorge Luis Borges', 'Argentinian', 1899) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (3, 'Isabel Allende', 'Chilean', 1942) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (4, 'Pablo Neruda', 'Chilean', 1904) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (5, 'Mario Vargas Llosa', 'Peruvian', 1936) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (6, 'Julio Cortazar', 'Argentinian', 1914) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (7, 'Miguel de Cervantes', 'Spanish', 1547) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (8, 'Federico Garcia Lorca', 'Spanish', 1898) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (9, 'Octavio Paz', 'Mexican', 1914) ON CONFLICT (id) DO NOTHING;
INSERT INTO authors (id, name, nationality, birth_year) VALUES (10, 'Carlos Fuentes', 'Mexican', 1928) ON CONFLICT (id) DO NOTHING;

-- Reset sequence
SELECT setval(pg_get_serial_sequence('authors', 'id'), COALESCE((SELECT MAX(id) FROM authors), 1));

-- == BOOKS (10 records) ==
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (1, 'Cien anos de soledad', '978-0307474728', 1967, 1) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (2, 'El amor en los tiempos del colera', '978-0307389732', 1985, 1) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (3, 'Ficciones', '978-0802130303', 1944, 2) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (4, 'El Aleph', '978-0142437889', 1949, 2) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (5, 'La casa de los espiritus', '978-0553383805', 1982, 3) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (6, 'Veinte poemas de amor', '978-0143039969', 1924, 4) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (7, 'La ciudad y los perros', '978-8420471839', 1963, 5) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (8, 'Rayuela', '978-8437604572', 1963, 6) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (9, 'Don Quijote de la Mancha', '978-0060934347', 1605, 7) ON CONFLICT (id) DO NOTHING;
INSERT INTO books (id, title, isbn, published_year, author_id) VALUES (10, 'Romancero gitano', '978-8420671819', 1928, 8) ON CONFLICT (id) DO NOTHING;

-- Reset sequence
SELECT setval(pg_get_serial_sequence('books', 'id'), COALESCE((SELECT MAX(id) FROM books), 1));

-- == LOANS (10 records) ==
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (1, 'Ana Lopez', 'ana@example.com', 1, '2025-01-10', '2025-01-25') ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (2, 'Carlos Ruiz', 'carlos@example.com', 3, '2025-01-15', '2025-02-01') ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (3, 'Maria Torres', 'maria@example.com', 5, '2025-02-01', NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (4, 'Pedro Garcia', 'pedro@example.com', 2, '2025-02-05', NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (5, 'Laura Martinez', 'laura@example.com', 7, '2025-01-20', '2025-02-03') ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (6, 'Juan Fernandez', 'juan@example.com', 9, '2025-02-10', NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (7, 'Sofia Navarro', 'sofia@example.com', 4, '2025-01-05', '2025-01-20') ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (8, 'Ana Lopez', 'ana@example.com', 8, '2025-02-15', NULL) ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (9, 'Diego Morales', 'diego@example.com', 6, '2025-01-25', '2025-02-08') ON CONFLICT (id) DO NOTHING;
INSERT INTO loans (id, borrower_name, borrower_email, book_id, loan_date, return_date) VALUES (10, 'Elena Vega', 'elena@example.com', 10, '2025-02-20', NULL) ON CONFLICT (id) DO NOTHING;

-- Reset sequence
SELECT setval(pg_get_serial_sequence('loans', 'id'), COALESCE((SELECT MAX(id) FROM loans), 1));
