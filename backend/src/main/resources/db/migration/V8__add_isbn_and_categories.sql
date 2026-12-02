CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_categories_name UNIQUE (name)
);

INSERT INTO categories (name) VALUES
    ('Algoritmos'),
    ('Arte'),
    ('Ciencia'),
    ('Desarrollo'),
    ('Historia'),
    ('Literatura'),
    ('Programación');

INSERT INTO categories (name)
SELECT DISTINCT b.category FROM books b
WHERE b.category IS NOT NULL AND b.category <> ''
  AND NOT EXISTS (SELECT 1 FROM categories c WHERE c.name = b.category);

ALTER TABLE books ADD COLUMN isbn VARCHAR(20) NOT NULL DEFAULT '';

-- Los registros creados por versiones anteriores no tenían ISBN. Se les asigna
-- un identificador técnico único con formato ISBN-13 para que la columna pueda
-- quedar obligatoria; el personal puede sustituirlo por el ISBN editorial real.
UPDATE books SET isbn = CONCAT('9780000000', LPAD(CAST(id AS CHAR), 3, '0')) WHERE isbn = '';
ALTER TABLE books ADD CONSTRAINT uq_books_isbn UNIQUE (isbn);
