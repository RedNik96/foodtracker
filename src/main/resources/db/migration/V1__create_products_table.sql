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
