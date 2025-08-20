CREATE SCHEMA IF NOT EXISTS inventory;

-- Tabella magazzini
CREATE TABLE inventory.warehouses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    location TEXT
);

-- Quantità per prodotto per magazzino
CREATE TABLE inventory.stock (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    reserved INT NOT NULL DEFAULT 0,
    last_updated TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (product_id, warehouse_id),
    FOREIGN KEY (warehouse_id) REFERENCES inventory.warehouses(id)
    -- product_id is a logical foreign key to product.products(id)
);

-- Movimenti di stock (audit log + storicizzazione)
CREATE TABLE inventory.stock_movements (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL,
    quantity_change INT NOT NULL,
    type VARCHAR(50) NOT NULL, -- es: "IN", "OUT", "RESERVE", "RELEASE", "CONFIRM"
    reference TEXT,            -- es: order ID
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (warehouse_id) REFERENCES inventory.warehouses(id)
);