CREATE SCHEMA IF NOT EXISTS product;

CREATE TABLE product.categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE product.products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price NUMERIC(10,2) NOT NULL,
    stock_quantity INT NOT NULL,
    category_id BIGINT default 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES product.categories(id)
);

-- alter table product.products alter column category_id set not null;
ALTER TABLE product.products
ALTER COLUMN category_id SET DEFAULT 1;

CREATE TABLE product.product_images (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    url TEXT NOT NULL,
    is_main BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (product_id) REFERENCES product.products(id) ON DELETE CASCADE
);

insert into product.categories (name, description) values ('UNCATEGORIZED', 'Default category for the products');