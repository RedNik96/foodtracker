CREATE TABLE articles (
    id         uuid PRIMARY KEY,
    name       varchar(255) NOT NULL,
    created_at timestamptz  NOT NULL DEFAULT now(),
    updated_at timestamptz  NOT NULL DEFAULT now()
);

-- set_updated_at() is defined in V1.
CREATE TRIGGER articles_set_updated_at
    BEFORE UPDATE ON articles
    FOR EACH ROW
    EXECUTE FUNCTION set_updated_at();

-- "Banana" and "banana" are the same article.
CREATE UNIQUE INDEX articles_name_key ON articles (lower(name));

CREATE TABLE article_products (
    article_id uuid NOT NULL REFERENCES articles (id) ON DELETE CASCADE,
    product_id uuid NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (article_id, product_id)
);

-- The primary key only serves lookups by article.
CREATE INDEX article_products_product_id_idx ON article_products (product_id);
