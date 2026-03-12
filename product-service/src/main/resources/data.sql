INSERT INTO products (
    name,
    description,
    price,
    status,
    count,
    created_at,
    updated_at
)
SELECT
    'Products-' || x AS name,
    'Description for Product-' || x AS description,
    ROUND(RAND() * 100000, 2) AS price,
    CASE WHEN MOD(x, 2) = 0 THEN TRUE ELSE FALSE END AS status,
    MOD(x, 100) AS count,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM SYSTEM_RANGE(1, 100000);
