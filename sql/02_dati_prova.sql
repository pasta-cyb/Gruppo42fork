BEGIN;

INSERT INTO reparto VALUES ('Cardiologia'), ('Neurologia');
INSERT INTO stanza VALUES ('Cardiologia', 1), ('Neurologia', 1);
INSERT INTO letto VALUES
    ('C1', 'Cardiologia', 1), ('C2', 'Cardiologia', 1),
    ('N1', 'Neurologia', 1), ('N2', 'Neurologia', 1);

INSERT INTO utente (login, password, ruolo, matricola, reparto) VALUES
    ('admin', 'admin', 'AMMINISTRATORE', NULL, NULL),
    ('rossi', 'rossi', 'MEDICO', 'M01', 'Cardiologia'),
    ('bianchi', 'bianchi', 'MEDICO', 'M02', 'Neurologia');

INSERT INTO paziente VALUES
    ('VRDNNA80A41F839X', 'Anna', 'Verdi'),
    ('NRELCU75B12F839Y', 'Luca', 'Neri');

INSERT INTO ricovero (paziente, letto, inizio, dimissione_prevista) VALUES
    ('VRDNNA80A41F839X', 'C1', (CURRENT_DATE - 2) + TIME '09:00', CURRENT_DATE + TIME '12:00'),
    ('NRELCU75B12F839Y', 'N1', (CURRENT_DATE - 1) + TIME '10:00', (CURRENT_DATE + 3) + TIME '12:00');

INSERT INTO turno (medico, giorno, ora_inizio, ora_fine) VALUES
    ('rossi', 1, '08:00', '20:00'), ('rossi', 2, '08:00', '20:00'),
    ('rossi', 3, '08:00', '20:00'), ('rossi', 4, '08:00', '20:00'),
    ('rossi', 5, '08:00', '20:00'), ('rossi', 6, '08:00', '20:00'),
    ('rossi', 7, '08:00', '20:00'), ('bianchi', 1, '08:00', '14:00');

COMMIT;
