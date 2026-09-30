-- Backfill empty carts for existing users who do not have a cart yet
INSERT INTO carts (id, user_id, created_at, updated_at)
SELECT uuidv7(), u.id, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users u
WHERE NOT EXISTS (
    SELECT 1 FROM carts c WHERE c.user_id = u.id
);
