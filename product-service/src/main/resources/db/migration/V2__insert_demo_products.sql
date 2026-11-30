-- V2 : produits de démonstration (insérés une seule fois, ils survivent aux redémarrages).

INSERT INTO products (name, description, price, quantity, version, created_at, updated_at)
VALUES ('Clavier mécanique', 'AZERTY, switches rouges', 89.90, 25, 0, NOW(), NOW()),
       ('Souris sans fil', 'Capteur optique 16000 DPI', 39.50, 40, 0, NOW(), NOW()),
       ('Écran 27 pouces', 'IPS, 2560x1440, 144 Hz', 279.00, 8, 0, NOW(), NOW());
