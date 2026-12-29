CREATE TABLE products (
    id                     uuid PRIMARY KEY,
    name                   varchar(255)  NOT NULL,
    brand                  varchar(255),
    calories_per_100g      numeric(6, 2) NOT NULL CHECK (calories_per_100g >= 0), -- kcal
    protein_per_100g       numeric(5, 2) NOT NULL CHECK (protein_per_100g BETWEEN 0 AND 100),
    carbohydrates_per_100g numeric(5, 2) NOT NULL CHECK (carbohydrates_per_100g BETWEEN 0 AND 100),
    fat_per_100g           numeric(5, 2) NOT NULL CHECK (fat_per_100g BETWEEN 0 AND 100),
    created_at             timestamptz   NOT NULL DEFAULT now(),
    updated_at             timestamptz   NOT NULL DEFAULT now()
);

-- Keeps updated_at current. Every table with that column needs a trigger using this function.
CREATE FUNCTION set_updated_at() RETURNS trigger
    LANGUAGE plpgsql AS
$$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$;

CREATE TRIGGER products_set_updated_at
    BEFORE UPDATE ON products
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();
