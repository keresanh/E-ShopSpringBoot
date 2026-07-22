INSERT INTO shop_user (
                       id,
    login,
    password,
    role,
    name,
    surname,
    phone_number,
    email
) VALUES (
          1,
    'admin',
    '$2a$12$Hb0UoXSsB4QtYE98VMwUH.jrB186EQQh9IFc9rp7F1Hag10euf0EW',
    'ADMIN',
    'System',
    'Administrator',
    '+420000000000',
    'admin@eshop.cz'
)ON CONFLICT (id) DO NOTHING;

SELECT setval('shop_user_seq', 1, true);