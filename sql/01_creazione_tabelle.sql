BEGIN;

CREATE TABLE reparto (
    nome VARCHAR(100) PRIMARY KEY
);

CREATE TABLE stanza (
    reparto VARCHAR(100) NOT NULL REFERENCES reparto(nome),
    numero INTEGER NOT NULL CHECK (numero > 0),
    PRIMARY KEY (reparto, numero)
);

CREATE TABLE letto (
    codice VARCHAR(30) PRIMARY KEY,
    reparto VARCHAR(100) NOT NULL,
    numero_stanza INTEGER NOT NULL,
    FOREIGN KEY (reparto, numero_stanza) REFERENCES stanza(reparto, numero)
);

CREATE TABLE utente (
    login VARCHAR(100) PRIMARY KEY,
    password VARCHAR(255) NOT NULL UNIQUE,
    ruolo VARCHAR(20) NOT NULL CHECK (ruolo IN ('AMMINISTRATORE', 'MEDICO')),
    matricola VARCHAR(30) UNIQUE,
    reparto VARCHAR(100) REFERENCES reparto(nome),
    CHECK ((ruolo = 'MEDICO' AND matricola IS NOT NULL AND reparto IS NOT NULL)
        OR (ruolo = 'AMMINISTRATORE' AND matricola IS NULL AND reparto IS NULL))
);

CREATE TABLE paziente (
    codice_fiscale VARCHAR(30) PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL
);

CREATE TABLE ricovero (
    id SERIAL PRIMARY KEY,
    paziente VARCHAR(30) NOT NULL REFERENCES paziente(codice_fiscale),
    letto VARCHAR(30) NOT NULL REFERENCES letto(codice),
    inizio TIMESTAMP NOT NULL,
    dimissione_prevista TIMESTAMP NOT NULL,
    dimissione_effettiva TIMESTAMP,
    CHECK (dimissione_prevista > inizio),
    CHECK (dimissione_effettiva IS NULL OR dimissione_effettiva > inizio)
);

CREATE TABLE turno (
    id SERIAL PRIMARY KEY,
    medico VARCHAR(100) NOT NULL REFERENCES utente(login),
    giorno INTEGER NOT NULL CHECK (giorno BETWEEN 1 AND 7),
    ora_inizio TIME NOT NULL,
    ora_fine TIME NOT NULL,
    CHECK (ora_inizio <> ora_fine)
);

CREATE TABLE prestazione (
    id SERIAL PRIMARY KEY,
    ricovero INTEGER NOT NULL REFERENCES ricovero(id),
    medico VARCHAR(100) NOT NULL REFERENCES utente(login),
    tipo VARCHAR(20) NOT NULL CHECK (LOWER(tipo) IN ('visita', 'intervento')),
    inizio TIMESTAMP NOT NULL,
    fine TIMESTAMP NOT NULL,
    esito TEXT NOT NULL DEFAULT 'In attesa di esito',
    CHECK (fine > inizio)
);

COMMIT;
