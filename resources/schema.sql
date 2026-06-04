DROP TABLE IF EXISTS livrari;
DROP TABLE IF EXISTS comenzi;
DROP TABLE IF EXISTS restaurante;
DROP TABLE IF EXISTS utilizatori;


CREATE TABLE utilizatori
(
    email TEXT    PRIMARY KEY,
    nume TEXT     NOT NULL,
    tip TEXT      NOT NULL,

    adresa_strada TEXT,
    adresa_numar  INTEGER,
    adresa_oras   TEXT,

    status_curier TEXT
);


CREATE TABLE restaurante
(
    nume TEXT PRIMARY KEY
);


CREATE TABLE comenzi
(
    id              INTEGER PRIMARY KEY,
    client_email    TEXT    NOT NULL,
    restaurant_nume TEXT    NOT NULL,
    numar_produse   INTEGER NOT NULL,
    FOREIGN KEY (client_email) REFERENCES utilizatori (email) ON DELETE CASCADE,
    FOREIGN KEY (restaurant_nume) REFERENCES restaurante (nume) ON DELETE CASCADE
);

CREATE TABLE livrari
(
    comanda_id     INTEGER PRIMARY KEY,
    curier_email   TEXT NOT NULL,
    status_livrare TEXT NOT NULL, -- 'PREGATIRE', 'IN_CURS_DE_LIVRARE', 'LIVRAT'
    FOREIGN KEY (comanda_id) REFERENCES comenzi (id) ON DELETE CASCADE,
    FOREIGN KEY (curier_email) REFERENCES utilizatori (email) ON DELETE CASCADE
);