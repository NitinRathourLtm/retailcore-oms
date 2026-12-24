CREATE TABLE orders
(
    id              UUID PRIMARY KEY,
    customer_id     UUID         NOT NULL,
    channel         VARCHAR(80)  NOT NULL,
    status          VARCHAR(30)  NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    location_id     UUID         NOT NULL
);
CREATE TABLE order_items
(
    id         UUID PRIMARY KEY,
    order_id   UUID    NOT NULL REFERENCES orders (id),
    product_id UUID    NOT NULL,
    quantity   INTEGER NOT NULL CHECK (quantity > 0)
);
CREATE TABLE inventory
(
    id                 UUID PRIMARY KEY,
    product_id         UUID    NOT NULL,
    location_id        UUID    NOT NULL,
    available_quantity INTEGER NOT NULL CHECK (available_quantity >= 0),
    reserved_quantity  INTEGER NOT NULL CHECK (reserved_quantity >= 0),
    UNIQUE (product_id, location_id)
);
