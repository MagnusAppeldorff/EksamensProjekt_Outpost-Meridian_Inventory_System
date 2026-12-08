CREATE DATABASE IF NOT EXISTS inventory_system;
USE inventory_system;

CREATE TABLE IF NOT EXISTS items (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    sub_category VARCHAR(50) NOT NULL,
    hand_type VARCHAR(30) DEFAULT 'None',
    weight_kg DECIMAL(5, 2) NOT NULL,
    max_stack INT NOT NULL DEFAULT 1,
    value INT NOT NULL DEFAULT 0,
    primary_stat VARCHAR(50),
    description TEXT
);

INSERT INTO items (id, name, category, sub_category, hand_type, weight_kg, max_stack, value, primary_stat, description) VALUES

    -- Weapons
    (1, 'Vibro-Kniv', 'Weapon', 'Melee', 'Main_Hand', 0.80, 1, 50, '15 DMG', 'Let overlevelseskniv med højfrekvent klinge til nærkamp.'),
    (2, 'Plasma-Økse', 'Weapon', 'Melee', 'Two_Handed', 4.50, 1, 220, '45 DMG', 'Tungt nærkampsvåben designet til at flække pansrede mål.'),
    (3, 'Pulse-Pistol', 'Weapon', 'Ranged', 'Main_Hand', 1.20, 1, 150, '22 DMG', 'Let og pålideligt sidevåben til ekspeditioner.'),
    (4, 'Meridian Gauss-Riffel', 'Weapon', 'Ranged', 'Two_Handed', 5.20, 1, 450, '65 DMG', 'Langtrækkende magnetisk riffel til præcisionsskud.'),

    -- Tools
    (5, 'Forstærket Hakke', 'Tool', 'Mining', 'Two_Handed', 3.50, 1, 40, 'Tier 1', 'Simpelt og robust startværktøj til at hugge almindelig malm og sten fri.'),
    (6, 'Laser-Skærer', 'Tool', 'Cutting', 'Main_Hand', 1.50, 1, 130, 'Tier 2', 'Enhåndsværktøj til at åbne låste containere og skære hårdere metaller.'),
    (7, 'Plasma-Boremaskine', 'Tool', 'Mining', 'Two_Handed', 11.50, 1, 320, 'Tier 3', 'Tungt tohåndsværktøj til at udvinde de sjældneste krystaller og dybe årer.'),

    -- Armor
    (8, 'Exo-Hjelm', 'Armor', 'Head', 'None', 2.50, 1, 160, '15 DEF', 'Beskyttende rumhjelm med indbygget iltforsyning og visir.'),
    (9, 'Termisk Brystplade', 'Armor', 'Chest', 'None', 8.50, 1, 350, '40 DEF', 'Kraftig rustning, der beskytter overkroppen mod skader og kulde.'),
    (10, 'Exo-Bukser', 'Armor', 'Legs', 'None', 4.80, 1, 240, '25 DEF', 'Forstærkede benbeskyttere med indbygget støtte til tung last.'),
    (11, 'Magnet-Støvler', 'Armor', 'Feet', 'None', 3.20, 1, 190, '10 DEF', 'Giver sikkert fodfæste i lav tyngdekraft og på ujævnt terræn.'),

    -- Consumable
    (12, 'Nano-Medkit', 'Consumable', 'Medical', 'None', 0.50, 5, 60, '+50 HP', 'Avanceret førstehjælpssæt, der hurtigt heler store skader.'),
    (13, 'Bandage', 'Consumable', 'Medical', 'None', 0.20, 10, 20, '+20 HP', 'Let forbinding til hurtig behandling af mindre sår i felten.'),
    (14, 'Energicelle', 'Consumable', 'Energy', 'None', 0.30, 10, 25, '+100 ENG', 'Genoplader værktøj, lommelygter og dragtens tekniske moduler.'),

    -- Technology
    (15, 'Xeno-Decoder', 'Technology', 'Utility', 'Off_Hand', 0.40, 1, 310, 'Decode', 'Aflæser og dekoder fremmede terminaler og krypterede låse.'),
    (16, 'Holo-Map', 'Technology', 'Utility', 'Off_Hand', 0.60, 1, 260, '3D Map', 'Projekterer et interaktivt 3D-kort over planetens terræn.'),
    (17, 'Drone', 'Technology', 'Utility', 'None', 1.50, 1, 400, 'Flying', 'Flyver og kan scanne nye områder.'),
    (18, 'Lille-Metal-Robot', 'Technology', 'Utility', 'None', 5.00, 1, 1200, 'Drive', 'Kører rundt i scannede områder og skaffer materialer.'),

    -- Miscellaneous
    (19, 'Titanium-Skrot', 'Miscellaneous', 'Resource', 'None', 1.50, 20, 15, 'Metal Mat', 'Metalrester fra vragdele, der bruges til at bygge udstyr.'),
    (20, 'Plasma-Krystal', 'Miscellaneous', 'Resource', 'None', 0.80, 10, 85, 'Rare Mat', 'Sjælden energikrystal udvundet fra planetens klippeformationer.'),
    (21, 'Obsidian-Malm', 'Miscellaneous', 'Resource', 'None', 2.20, 10, 45, 'Ore', 'Tung, vulkansk stenart rig på sjældne metaller til forstærkning.'),
    (22, 'Iridium-Støv', 'Miscellaneous', 'Resource', 'None', 0.50, 15, 90, 'Rare Ore', 'Finmalet, værdifuldt rummetal der ofte findes i meteoritkratere.')
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    category = VALUES(category),
    sub_category = VALUES(sub_category),
    hand_type = VALUES(hand_type),
    weight_kg = VALUES(weight_kg),
    max_stack = VALUES(max_stack),
    value = VALUES(value),
    primary_stat = VALUES(primary_stat),
    description = VALUES(description);

CREATE TABLE IF NOT EXISTS inventory_status (
    id INT PRIMARY KEY,
    credits INT NOT NULL DEFAULT 500,
    unlocked_slots INT NOT NULL DEFAULT 40,
    main_hand_item_id INT NULL,
    off_hand_item_id INT NULL,
    FOREIGN KEY (main_hand_item_id) REFERENCES items(id),
    FOREIGN KEY (off_hand_item_id) REFERENCES items(id)
);

CREATE TABLE IF NOT EXISTS inventory_slots (
    slot_index INT PRIMARY KEY,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (item_id) REFERENCES items(id)
);

INSERT INTO inventory_status (id, credits, unlocked_slots, main_hand_item_id, off_hand_item_id)
VALUES (1, 500, 40, NULL, NULL)
ON DUPLICATE KEY UPDATE id = id;
