USE ukiyo;

CREATE TABLE jewelry_groups (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NULL
) ENGINE=InnoDB;


CREATE TABLE jewelry_types (
    id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    name VARCHAR(50) NOT NULL UNIQUE,
    has_cord BOOLEAN NOT NULL,
    CONSTRAINT chk_type_cord CHECK (has_cord IN (0, 1)),
    UNIQUE (id, group_id),
    UNIQUE (id, has_cord),
    CONSTRAINT fk_type_group FOREIGN KEY (group_id) REFERENCES jewelry_groups(id)
) ENGINE=InnoDB;

CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type_id INT NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    CONSTRAINT chk_product_price CHECK (price > 0),
    CONSTRAINT fk_product_type FOREIGN KEY (type_id) REFERENCES jewelry_types(id)
) ENGINE=InnoDB;

CREATE TABLE designs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    group_id INT NOT NULL,
    name VARCHAR(120) NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    UNIQUE (id, group_id),
    CONSTRAINT fk_design_group FOREIGN KEY (group_id) REFERENCES jewelry_groups(id)
) ENGINE=InnoDB;

CREATE TABLE custom_prices (
    type_id INT NOT NULL,
    design_id INT NOT NULL,
    group_id INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (type_id, design_id),
    CONSTRAINT chk_custom_price CHECK (price > 0),
    CONSTRAINT fk_price_type_group FOREIGN KEY (type_id, group_id)
        REFERENCES jewelry_types(id, group_id),
    CONSTRAINT fk_price_design_group FOREIGN KEY (design_id, group_id)
        REFERENCES designs(id, group_id)
) ENGINE=InnoDB;

CREATE TABLE base_colors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    image_path VARCHAR(500) NOT NULL
) ENGINE=InnoDB;


CREATE TABLE cord_colors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    hex_code CHAR(7) NOT NULL,
    CONSTRAINT chk_cord_hex CHECK (hex_code REGEXP '^#[0-9A-Fa-f]{6}$')
) ENGINE=InnoDB;


CREATE TABLE palettes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    image_path VARCHAR(500) NOT NULL
) ENGINE=InnoDB;


CREATE TABLE custom_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type_id INT NOT NULL,
    design_id INT NOT NULL,
    base_color_id INT NOT NULL,
    palette_id INT NOT NULL,
    cord_color_id INT NULL,
    has_cord BOOLEAN GENERATED ALWAYS AS (cord_color_id IS NOT NULL) STORED,
    CONSTRAINT fk_item_price FOREIGN KEY (type_id, design_id)
        REFERENCES custom_prices(type_id, design_id),
    CONSTRAINT fk_item_cord_rule FOREIGN KEY (type_id, has_cord)
        REFERENCES jewelry_types(id, has_cord),
    CONSTRAINT fk_item_base_color FOREIGN KEY (base_color_id) REFERENCES base_colors(id),
    CONSTRAINT fk_item_palette FOREIGN KEY (palette_id) REFERENCES palettes(id),
    CONSTRAINT fk_item_cord_color FOREIGN KEY (cord_color_id) REFERENCES cord_colors(id)
) ENGINE=InnoDB;

CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(25) NOT NULL,
    email VARCHAR(254) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    city VARCHAR(100) NOT NULL,
    post_office VARCHAR(150) NOT NULL,
    payment_method ENUM('PREPAYMENT', 'COD') NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(14,2) NOT NULL,
    CONSTRAINT chk_order_amount CHECK (total_amount > 0),
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
) ENGINE=InnoDB;


CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NULL,
    custom_item_id INT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_order_quantity CHECK (quantity >= 1),
    CONSTRAINT chk_order_unit_price CHECK (unit_price > 0),
    CONSTRAINT chk_one_item CHECK (
        (product_id IS NOT NULL AND custom_item_id IS NULL) OR
        (product_id IS NULL AND custom_item_id IS NOT NULL)
    ),
    CONSTRAINT fk_line_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_line_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_line_custom FOREIGN KEY (custom_item_id) REFERENCES custom_items(id)
) ENGINE=InnoDB;

START TRANSACTION;

INSERT INTO jewelry_groups (id, name, description) VALUES
    (1, 'Large', 'Round base, 25–28 mm in diameter.'),
    (2, 'Small', 'Round base, 11–13 mm in diameter.');

INSERT INTO jewelry_types (id, group_id, name, has_cord) VALUES
    (1, 1, 'Pendant',  TRUE),
    (2, 1, 'Brooch',   FALSE),
    (3, 2, 'Earrings', FALSE),
    (4, 2, 'Ring',     FALSE);

INSERT INTO base_colors (name, image_path) VALUES
    ('Silver', '/images/base-colors/silver.jpg'),
    ('Rhodium', '/images/base-colors/rhodium.jpg'),
    ('Gun Black', '/images/base-colors/gun-black.jpg'),
    ('Black', '/images/base-colors/black.jpg'),
    ('Gold', '/images/base-colors/gold.jpg'),
    ('Antique Gold', '/images/base-colors/antique-gold.jpg'),
    ('Bronze', '/images/base-colors/bronze.jpg'),
    ('Antique Bronze', '/images/base-colors/antique-bronze.jpg'),
    ('Copper', '/images/base-colors/copper.jpg'),
    ('KC Gold', '/images/base-colors/kc-gold.jpg'),
    ('Antique Silver', '/images/base-colors/antique-silver.jpg');

INSERT INTO cord_colors (name, hex_code) VALUES
    ('Black', '#000000'),
    ('Brown', '#795548'),
    ('Pink', '#E9A0B1');

COMMIT;


-- add jewelry reference data
USE ukiyo;
INSERT INTO products (type_id, name, description, price, image_path)
SELECT
    t.id,'Forget-me-not','A handmade polymer clay pendant with a round base.',350.00,'/images/products/forget-me-not-1.jpg'
FROM jewelry_types AS t
LEFT JOIN products AS p
    ON p.type_id = t.id AND p.name = 'Forget-me-not'
WHERE t.name = 'Pendant' AND p.id IS NULL;

SELECT
    p.id,CONCAT('P-', p.id) AS jewelry_id,t.name AS jewelry_type,p.name,p.price,p.image_path
FROM products AS p
JOIN jewelry_types AS t ON t.id = p.type_id
WHERE t.name = 'Pendant' AND p.name = 'Forget-me-not';
