CREATE TABLE IF NOT EXISTS clienti (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nume TEXT NOT NULL,
    prenume TEXT NOT NULL,
    cnp TEXT NOT NULL UNIQUE,
    data_nasterii TEXT,
    email TEXT,
    telefon TEXT
);

CREATE TABLE IF NOT EXISTS conturi (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    iban TEXT NOT NULL UNIQUE,
    client_id INTEGER NOT NULL,
    sold REAL NOT NULL DEFAULT 0,
    valuta TEXT NOT NULL,
    status TEXT NOT NULL,
    tip TEXT NOT NULL,
    extra REAL DEFAULT 0,
    FOREIGN KEY (client_id) REFERENCES clienti(id)
);

CREATE TABLE IF NOT EXISTS tranzactii (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cont_sursa_id INTEGER,
    cont_destinatie_id INTEGER,
    suma REAL NOT NULL,
    tip TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    descriere TEXT
);

CREATE TABLE IF NOT EXISTS carduri (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    numar TEXT NOT NULL UNIQUE,
    cont_id INTEGER NOT NULL,
    data_expirare TEXT,
    tip TEXT NOT NULL,
    FOREIGN KEY (cont_id) REFERENCES conturi(id)
);

CREATE TABLE IF NOT EXISTS credite (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    client_id INTEGER NOT NULL,
    suma REAL NOT NULL,
    durata_luni INTEGER NOT NULL,
    dobanda_anuala REAL NOT NULL,
    data_acordare TEXT NOT NULL,
    FOREIGN KEY (client_id) REFERENCES clienti(id)
);
