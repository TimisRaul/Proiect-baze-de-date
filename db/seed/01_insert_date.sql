BEGIN;

-- 1. CLIENT
INSERT INTO CLIENT (Nume, Prenume_Firma, CNP_CUI, Adresa, Telefon, Email)
VALUES
    ('Popescu', 'Ion', '1900101223344', 'Str. Florilor 10, Cluj-Napoca', '0721111222', 'ion.popescu@email.com'),
    ('Ionescu', 'SC Ionescu SRL', 'RO12345678', 'Bd. Independentei 5, Bucuresti', '0733222111', 'office@ionescusrl.ro'),
    ('Marin', 'Elena', '2920514123456', 'Str. Victoriei 22, Timisoara', '0740112233', 'elena.marin@email.com');

-- 2. AGENT
INSERT INTO AGENT (Nume, Prenume, Cod_Licenta, Telefon, Email, Procent_Comision)
VALUES
    ('Vasilescu', 'Mihai', 'AG-2026-01', '0744555666', 'mihai.vasilescu@asig.ro', 10.00),
    ('Dumitrescu', 'Ana', 'AG-2026-02', '0744888999', 'ana.dumitrescu@asig.ro', 12.50);

-- 3. TIP_ASIGURARE
INSERT INTO TIP_ASIGURARE (Denumire, Descriere, Suma_Maxima_Acoperita)
VALUES
    ('CASCO Auto', 'Asigurare facultativa pentru avarii si furt', 50000.00),
    ('RCA Auto', 'Asigurare obligatorie de raspundere civila', 100000.00),
    ('Locuinta', 'Protectie impotriva incendiilor, inundatiilor si cutremurelor', 120000.00);

-- 4. EXPERT
INSERT INTO EXPERT (Nume, Prenume, Specializare, Telefon, Email)
VALUES
    ('Georgescu', 'Radu', 'Daune Auto Materiale', '0755666777', 'radu.georgescu@asig.ro'),
    ('Stanciu', 'Ioana', 'Evaluare Imobile si Bunuri', '0755999000', 'ioana.stanciu@asig.ro');

-- 5. METODA_PLATA
INSERT INTO METODA_PLATA (Denumire, Descriere, Necesita_Referinta)
VALUES
    ('Card Bancar', 'Plata online sau la POS', TRUE),
    ('Ordin de Plata', 'Transfer bancar prin cont IBAN', TRUE),
    ('Numerar', 'Plata cash la sediu sau agentie', FALSE);

-- 6. UTILIZATOR
INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'admin', 'admin123', 'ADMIN', NULL, NULL, NULL, TRUE;

INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'mvasilescu', 'agent123', 'AGENT', a.ID_Agent, NULL, NULL, TRUE
FROM AGENT a WHERE a.Cod_Licenta = 'AG-2026-01';

INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'ipopescu', 'client123', 'CLIENT', NULL, c.ID_Client, NULL, TRUE
FROM CLIENT c WHERE c.CNP_CUI = '1900101223344';

INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'rgeorgescu', 'expert123', 'EXPERT', NULL, NULL, e.ID_Expert, TRUE
FROM EXPERT e WHERE e.Email = 'radu.georgescu@asig.ro';

-- 7. POLITA (stare uniforma ACTIVA)
INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare)
SELECT 'POL-2026-001', c.ID_Client, a.ID_Agent, t.ID_Tip, DATE '2026-03-01', DATE '2026-03-02', DATE '2027-03-01', 40000.00, 2500.00, 'ACTIVA'
FROM CLIENT c CROSS JOIN AGENT a CROSS JOIN TIP_ASIGURARE t
WHERE c.CNP_CUI = '1900101223344' AND a.Cod_Licenta = 'AG-2026-01' AND t.Denumire = 'CASCO Auto';

INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare)
SELECT 'POL-2026-002', c.ID_Client, a.ID_Agent, t.ID_Tip, DATE '2026-03-05', DATE '2026-03-06', DATE '2027-03-05', 100000.00, 1400.00, 'ACTIVA'
FROM CLIENT c CROSS JOIN AGENT a CROSS JOIN TIP_ASIGURARE t
WHERE c.CNP_CUI = 'RO12345678' AND a.Cod_Licenta = 'AG-2026-02' AND t.Denumire = 'RCA Auto';

INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare)
SELECT 'POL-2026-003', c.ID_Client, a.ID_Agent, t.ID_Tip, DATE '2026-02-15', DATE '2026-02-16', DATE '2027-02-15', 90000.00, 950.00, 'ACTIVA'
FROM CLIENT c CROSS JOIN AGENT a CROSS JOIN TIP_ASIGURARE t
WHERE c.CNP_CUI = '2920514123456' AND a.Cod_Licenta = 'AG-2026-01' AND t.Denumire = 'Locuinta';

-- 8. BUN_ASIGURAT
INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, Serie_Identificare, Valoare_Estimata)
SELECT p.ID_Polita, 'AUTO', 'Autoturism VW Passat 2.0 TDI', 'Cluj-Napoca', 'WVWZZZ3CZ9E123456', 42000.00
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-001';

INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, Serie_Identificare, Valoare_Estimata)
SELECT p.ID_Polita, 'AUTO', 'Autoutilitara Ford Transit', 'Bucuresti', 'WF0XXXTTGX1234567', 35000.00
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-002';

INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, Serie_Identificare, Valoare_Estimata)
SELECT p.ID_Polita, 'IMOBIL', 'Apartament 3 camere', 'Str. Victoriei 22, Timisoara', 'CF-40512-TM', 95000.00
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-003';

-- 9. BENEFICIAR
INSERT INTO BENEFICIAR (ID_Polita, Nume, Prenume, CNP, Relatie_cu_Asiguratul, Procent_Beneficiu)
SELECT p.ID_Polita, 'Popescu', 'Maria', '2910304223344', 'Sotie', 100.00
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-001';

INSERT INTO BENEFICIAR (ID_Polita, Nume, Prenume, CNP, Relatie_cu_Asiguratul, Procent_Beneficiu)
SELECT p.ID_Polita, 'Marin', 'Andrei', '1880710123456', 'Sot', 100.00
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-003';

-- 10. COMISION (daca ai trigger AFTER INSERT pe POLITA, sterge dublurile inainte sau lasa triggerul sa insereze)
INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita, 10.00, 250.00, DATE '2026-03-01', 'NEPLATIT'
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-001'
ON CONFLICT (ID_Polita) DO NOTHING;

INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita, 12.50, 175.00, DATE '2026-03-05', 'PLATIT'
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-002'
ON CONFLICT (ID_Polita) DO NOTHING;

INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita, 10.00, 95.00, DATE '2026-02-15', 'NEPLATIT'
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-003'
ON CONFLICT (ID_Polita) DO NOTHING;

-- 11. DOSAR_DAUNA (stadii uniforme IN_ANALIZA / APROBAT)
INSERT INTO DOSAR_DAUNA (ID_Polita, ID_Expert, Data_Eveniment, Data_Inregistrare, Descriere, Suma_Solicitata, Suma_Aprobata, Stadiu)
SELECT p.ID_Polita, e.ID_Expert, DATE '2026-04-10', DATE '2026-04-11', 'Avarie bara fata si far dreapta in parcare', 4200.00, NULL, 'IN_ANALIZA'
FROM POLITA p CROSS JOIN EXPERT e
WHERE p.Nr_Polita = 'POL-2026-001' AND e.Email = 'radu.georgescu@asig.ro';

INSERT INTO DOSAR_DAUNA (ID_Polita, ID_Expert, Data_Eveniment, Data_Inregistrare, Descriere, Suma_Solicitata, Suma_Aprobata, Stadiu)
SELECT p.ID_Polita, e.ID_Expert, DATE '2026-04-18', DATE '2026-04-19', 'Coliziune usoara in trafic', 3100.00, 2800.00, 'APROBAT'
FROM POLITA p CROSS JOIN EXPERT e
WHERE p.Nr_Polita = 'POL-2026-002' AND e.Email = 'radu.georgescu@asig.ro';

-- 12. DOCUMENT_DAUNA
INSERT INTO DOCUMENT_DAUNA (ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier)
SELECT d.ID_Dauna, 'foto_avarie_1.jpg', 'FOTO', '/docs/daune/1/foto_avarie_1.jpg'
FROM DOSAR_DAUNA d JOIN POLITA p ON p.ID_Polita = d.ID_Polita
WHERE p.Nr_Polita = 'POL-2026-001' AND d.Data_Eveniment = DATE '2026-04-10';

INSERT INTO DOCUMENT_DAUNA (ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier)
SELECT d.ID_Dauna, 'proces_verbal_politie.pdf', 'PROCES_VERBAL', '/docs/daune/2/proces_verbal_politie.pdf'
FROM DOSAR_DAUNA d JOIN POLITA p ON p.ID_Polita = d.ID_Polita
WHERE p.Nr_Polita = 'POL-2026-002' AND d.Data_Eveniment = DATE '2026-04-18';

-- 13. PLATA (tipuri uniforme PRIMA_ASIGURARE / DESPAGUBIRE_DAUNA)
INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT p.ID_Polita, NULL, m.ID_Metoda, DATE '2026-03-01', 2500.00, 'PRIMA_ASIGURARE', 'TXN-CARD-889911'
FROM POLITA p CROSS JOIN METODA_PLATA m
WHERE p.Nr_Polita = 'POL-2026-001' AND m.Denumire = 'Card Bancar';

INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT p.ID_Polita, NULL, m.ID_Metoda, DATE '2026-03-05', 1400.00, 'PRIMA_ASIGURARE', 'OP-2026-00452'
FROM POLITA p CROSS JOIN METODA_PLATA m
WHERE p.Nr_Polita = 'POL-2026-002' AND m.Denumire = 'Ordin de Plata';

INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT p.ID_Polita, d.ID_Dauna, m.ID_Metoda, DATE '2026-04-25', 2800.00, 'DESPAGUBIRE_DAUNA', 'OP-DAUNA-102'
FROM POLITA p
JOIN DOSAR_DAUNA d ON d.ID_Polita = p.ID_Polita AND d.Data_Eveniment = DATE '2026-04-18'
CROSS JOIN METODA_PLATA m
WHERE p.Nr_Polita = 'POL-2026-002' AND m.Denumire = 'Ordin de Plata';

-- 14. ISTORIC_STATUS_POLITA
INSERT INTO ISTORIC_STATUS_POLITA (ID_Polita, Stare_Veche, Stare_Noua, Motiv)
SELECT p.ID_Polita, 'IN_ASTEPTARE', 'ACTIVA', 'Confirmare plata prima asigurare'
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-001';

INSERT INTO ISTORIC_STATUS_POLITA (ID_Polita, Stare_Veche, Stare_Noua, Motiv)
SELECT p.ID_Polita, 'IN_ASTEPTARE', 'ACTIVA', 'Confirmare transfer bancar'
FROM POLITA p WHERE p.Nr_Polita = 'POL-2026-002';

-- 15. NOTIFICARE
INSERT INTO NOTIFICARE (ID_Client, Canal, Tip_Notificare, Mesaj, Status)
SELECT c.ID_Client, 'EMAIL', 'EMITERE_POLITA', 'Polita dumneavoastra POL-2026-001 a fost emisa cu succes.', 'TRIMIS'
FROM CLIENT c WHERE c.CNP_CUI = '1900101223344';

INSERT INTO NOTIFICARE (ID_Client, Canal, Tip_Notificare, Mesaj, Status)
SELECT c.ID_Client, 'SMS', 'PLATA_PRIMITA', 'Am inregistrat plata aferenta politei POL-2026-002.', 'TRIMIS'
FROM CLIENT c WHERE c.CNP_CUI = 'RO12345678';

COMMIT;