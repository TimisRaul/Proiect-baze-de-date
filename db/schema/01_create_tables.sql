-- 1. CLIENT
INSERT INTO CLIENT (Nume, Prenume_Firma, CNP_CUI, Adresa, Telefon, Email)
VALUES
    ('Popescu', 'Ion', '1900101223344', 'Str. Florilor, Nr. 10, Cluj-Napoca', '0721111222', 'ion.popescu@email.com'),
    ('Ionescu', 'SC Ionescu SRL', 'RO12345678', 'Bd. Independentei, Nr. 5, Bucuresti', '0733222111', 'office@ionescusrl.ro'),
    ('Marin', 'Elena', '2920514123456', 'Str. Victoriei, Nr. 22, Timisoara', '0740112233', 'elena.marin@email.com')
ON CONFLICT (CNP_CUI) DO NOTHING;

-- 2. AGENT
INSERT INTO AGENT (Nume, Prenume, Cod_Licenta, Telefon, Email, Procent_Comision)
VALUES
    ('Vasilescu', 'Mihai', 'AG-2026-01', '0744555666', 'mihai.vasilescu@asig.ro', 10.00),
    ('Dumitrescu', 'Ana', 'AG-2026-02', '0744888999', 'ana.dumitrescu@asig.ro', 12.50)
ON CONFLICT (Cod_Licenta) DO NOTHING;

-- 3. TIP_ASIGURARE (inseram doar daca nu exista deja denumirea)
INSERT INTO TIP_ASIGURARE (Denumire, Descriere, Suma_Maxima_Acoperita)
SELECT v.Denumire, v.Descriere, v.Suma_Maxima_Acoperita
FROM (VALUES
    ('CASCO Auto', 'Asigurare facultativa pentru avarii si furt', 50000.00),
    ('RCA Auto', 'Asigurare obligatorie de raspundere civila', 100000.00),
    ('Locuinta', 'Protectie impotriva incendiilor, inundatiilor si cutremurelor', 120000.00)
) AS v(Denumire, Descriere, Suma_Maxima_Acoperita)
WHERE NOT EXISTS (
    SELECT 1 FROM TIP_ASIGURARE t WHERE t.Denumire = v.Denumire
);

-- 4. EXPERT
INSERT INTO EXPERT (Nume, Prenume, Specializare, Telefon, Email)
SELECT v.Nume, v.Prenume, v.Specializare, v.Telefon, v.Email
FROM (VALUES
    ('Georgescu', 'Radu', 'Daune Auto Materiale', '0755666777', 'radu.georgescu@asig.ro'),
    ('Stanciu', 'Ioana', 'Evaluare Imobile si Bunuri', '0755999000', 'ioana.stanciu@asig.ro')
) AS v(Nume, Prenume, Specializare, Telefon, Email)
WHERE NOT EXISTS (
    SELECT 1 FROM EXPERT e WHERE e.Email = v.Email
);

-- 5. METODA_PLATA
INSERT INTO METODA_PLATA (Denumire, Descriere, Necesita_Referinta)
VALUES
    ('Card Bancar', 'Plata online sau la POS', TRUE),
    ('Ordin de Plata', 'Transfer bancar prin cont IBAN', TRUE),
    ('Numerar', 'Plata cash la sediu sau agentie', FALSE)
ON CONFLICT (Denumire) DO NOTHING;

-- 6. UTILIZATOR
INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'admin', 'pbkdf2_demo_hash_admin_12345', 'Admin', NULL, NULL, NULL, TRUE
WHERE NOT EXISTS (SELECT 1 FROM UTILIZATOR WHERE Username = 'admin');

INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'mvasilescu', 'pbkdf2_demo_hash_agent_12345', 'Agent', a.ID_Agent, NULL, NULL, TRUE
FROM AGENT a
WHERE a.Cod_Licenta = 'AG-2026-01'
  AND NOT EXISTS (SELECT 1 FROM UTILIZATOR WHERE Username = 'mvasilescu');

INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'ipopescu', 'pbkdf2_demo_hash_client_12345', 'Client', NULL, c.ID_Client, NULL, TRUE
FROM CLIENT c
WHERE c.CNP_CUI = '1900101223344'
  AND NOT EXISTS (SELECT 1 FROM UTILIZATOR WHERE Username = 'ipopescu');

INSERT INTO UTILIZATOR (Username, Parola_Hash, Rol, ID_Agent, ID_Client, ID_Expert, Activ)
SELECT 'rgeorgescu', 'pbkdf2_demo_hash_expert_12345', 'Expert', NULL, NULL, e.ID_Expert, TRUE
FROM EXPERT e
WHERE e.Email = 'radu.georgescu@asig.ro'
  AND NOT EXISTS (SELECT 1 FROM UTILIZATOR WHERE Username = 'rgeorgescu');

-- 7. POLITA
INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare)
SELECT 'POL-2026-001', c.ID_Client, a.ID_Agent, t.ID_Tip, DATE '2026-03-01', DATE '2026-03-02', DATE '2027-03-01', 40000.00, 2500.00, 'Activa'
FROM CLIENT c
CROSS JOIN AGENT a
CROSS JOIN TIP_ASIGURARE t
WHERE c.CNP_CUI = '1900101223344'
  AND a.Cod_Licenta = 'AG-2026-01'
  AND t.Denumire = 'CASCO Auto'
ON CONFLICT (Nr_Polita) DO NOTHING;

INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare)
SELECT 'POL-2026-002', c.ID_Client, a.ID_Agent, t.ID_Tip, DATE '2026-03-05', DATE '2026-03-06', DATE '2027-03-05', 100000.00, 1400.00, 'Activa'
FROM CLIENT c
CROSS JOIN AGENT a
CROSS JOIN TIP_ASIGURARE t
WHERE c.CNP_CUI = 'RO12345678'
  AND a.Cod_Licenta = 'AG-2026-02'
  AND t.Denumire = 'RCA Auto'
ON CONFLICT (Nr_Polita) DO NOTHING;

INSERT INTO POLITA (Nr_Polita, ID_Client, ID_Agent, ID_Tip, Data_Emiterii, Data_Inceput, Data_Expirarii, Suma_Asigurata, Prima_Asigurare, Stare)
SELECT 'POL-2026-003', c.ID_Client, a.ID_Agent, t.ID_Tip, DATE '2026-02-15', DATE '2026-02-16', DATE '2027-02-15', 90000.00, 950.00, 'Activa'
FROM CLIENT c
CROSS JOIN AGENT a
CROSS JOIN TIP_ASIGURARE t
WHERE c.CNP_CUI = '2920514123456'
  AND a.Cod_Licenta = 'AG-2026-01'
  AND t.Denumire = 'Locuinta'
ON CONFLICT (Nr_Polita) DO NOTHING;

-- 8. BUN_ASIGURAT
INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, Serie_Identificare, Valoare_Estimata)
SELECT p.ID_Polita, 'Auto', 'Autoturism VW Passat 2.0 TDI', 'Cluj-Napoca', 'WVWZZZ3CZ9E123456', 42000.00
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-001'
  AND NOT EXISTS (SELECT 1 FROM BUN_ASIGURAT b WHERE b.ID_Polita = p.ID_Polita AND b.Serie_Identificare = 'WVWZZZ3CZ9E123456');

INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, Serie_Identificare, Valoare_Estimata)
SELECT p.ID_Polita, 'Auto', 'Autoutilitara Ford Transit', 'Bucuresti', 'WF0XXXTTGX1234567', 35000.00
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-002'
  AND NOT EXISTS (SELECT 1 FROM BUN_ASIGURAT b WHERE b.ID_Polita = p.ID_Polita AND b.Serie_Identificare = 'WF0XXXTTGX1234567');

INSERT INTO BUN_ASIGURAT (ID_Polita, Tip_Bun, Descriere, Adresa_Locatie, Serie_Identificare, Valoare_Estimata)
SELECT p.ID_Polita, 'Imobil', 'Apartament 3 camere', 'Str. Victoriei, Nr. 22, Timisoara', 'CF-40512-TM', 95000.00
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-003'
  AND NOT EXISTS (SELECT 1 FROM BUN_ASIGURAT b WHERE b.ID_Polita = p.ID_Polita AND b.Serie_Identificare = 'CF-40512-TM');

-- 9. BENEFICIAR
INSERT INTO BENEFICIAR (ID_Polita, Nume, Prenume, CNP, Relatie_cu_Asiguratul, Procent_Beneficiu)
SELECT p.ID_Polita, 'Popescu', 'Maria', '2910304223344', 'Sotie', 100.00
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-001'
  AND NOT EXISTS (SELECT 1 FROM BENEFICIAR b WHERE b.ID_Polita = p.ID_Polita AND b.CNP = '2910304223344');

INSERT INTO BENEFICIAR (ID_Polita, Nume, Prenume, CNP, Relatie_cu_Asiguratul, Procent_Beneficiu)
SELECT p.ID_Polita, 'Marin', 'Andrei', '1880710123456', 'Sot', 100.00
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-003'
  AND NOT EXISTS (SELECT 1 FROM BENEFICIAR b WHERE b.ID_Polita = p.ID_Polita AND b.CNP = '1880710123456');

-- 10. COMISION (daca ai deja trigger AFTER INSERT pe POLITA, s-ar putea sa fie deja creat)
INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita, 10.00, 250.00, DATE '2026-03-01', 'Neplatit'
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-001'
  AND NOT EXISTS (SELECT 1 FROM COMISION cm WHERE cm.ID_Polita = p.ID_Polita);

INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita, 12.50, 175.00, DATE '2026-03-05', 'Platit'
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-002'
  AND NOT EXISTS (SELECT 1 FROM COMISION cm WHERE cm.ID_Polita = p.ID_Polita);

INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita, 10.00, 95.00, DATE '2026-02-15', 'Neplatit'
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-003'
  AND NOT EXISTS (SELECT 1 FROM COMISION cm WHERE cm.ID_Polita = p.ID_Polita);

-- 11. DOSAR_DAUNA
INSERT INTO DOSAR_DAUNA (ID_Polita, ID_Expert, Data_Eveniment, Data_Inregistrare, Descriere, Suma_Solicitata, Suma_Aprobata, Stadiu)
SELECT p.ID_Polita, e.ID_Expert, DATE '2026-04-10', DATE '2026-04-11', 'Avarie bara fata si far dreapta in parcare', 4200.00, NULL, 'In analiza'
FROM POLITA p
CROSS JOIN EXPERT e
WHERE p.Nr_Polita = 'POL-2026-001'
  AND e.Email = 'radu.georgescu@asig.ro'
  AND NOT EXISTS (
      SELECT 1 FROM DOSAR_DAUNA d
      WHERE d.ID_Polita = p.ID_Polita AND d.Data_Eveniment = DATE '2026-04-10'
  );

INSERT INTO DOSAR_DAUNA (ID_Polita, ID_Expert, Data_Eveniment, Data_Inregistrare, Descriere, Suma_Solicitata, Suma_Aprobata, Stadiu)
SELECT p.ID_Polita, e.ID_Expert, DATE '2026-04-18', DATE '2026-04-19', 'Coliziune usoara in trafic', 3100.00, 2800.00, 'Aprobat'
FROM POLITA p
CROSS JOIN EXPERT e
WHERE p.Nr_Polita = 'POL-2026-002'
  AND e.Email = 'radu.georgescu@asig.ro'
  AND NOT EXISTS (
      SELECT 1 FROM DOSAR_DAUNA d
      WHERE d.ID_Polita = p.ID_Polita AND d.Data_Eveniment = DATE '2026-04-18'
  );

-- 12. DOCUMENT_DAUNA
INSERT INTO DOCUMENT_DAUNA (ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier)
SELECT d.ID_Dauna, 'foto_avarie_1.jpg', 'Foto', '/docs/daune/1/foto_avarie_1.jpg'
FROM DOSAR_DAUNA d
JOIN POLITA p ON p.ID_Polita = d.ID_Polita
WHERE p.Nr_Polita = 'POL-2026-001' AND d.Data_Eveniment = DATE '2026-04-10'
  AND NOT EXISTS (SELECT 1 FROM DOCUMENT_DAUNA doc WHERE doc.ID_Dauna = d.ID_Dauna AND doc.Nume_Fisier = 'foto_avarie_1.jpg');

INSERT INTO DOCUMENT_DAUNA (ID_Dauna, Nume_Fisier, Tip_Document, Cale_Fisier)
SELECT d.ID_Dauna, 'proces_verbal_politie.pdf', 'PV Politie', '/docs/daune/2/proces_verbal_politie.pdf'
FROM DOSAR_DAUNA d
JOIN POLITA p ON p.ID_Polita = d.ID_Polita
WHERE p.Nr_Polita = 'POL-2026-002' AND d.Data_Eveniment = DATE '2026-04-18'
  AND NOT EXISTS (SELECT 1 FROM DOCUMENT_DAUNA doc WHERE doc.ID_Dauna = d.ID_Dauna AND doc.Nume_Fisier = 'proces_verbal_politie.pdf');

-- 13. PLATA
INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT p.ID_Polita, NULL, m.ID_Metoda, DATE '2026-03-01', 2500.00, 'Prima asigurare', 'TXN-CARD-889911'
FROM POLITA p
CROSS JOIN METODA_PLATA m
WHERE p.Nr_Polita = 'POL-2026-001' AND m.Denumire = 'Card Bancar'
  AND NOT EXISTS (SELECT 1 FROM PLATA pl WHERE pl.Referinta_Bancara = 'TXN-CARD-889911');

INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT p.ID_Polita, NULL, m.ID_Metoda, DATE '2026-03-05', 1400.00, 'Prima asigurare', 'OP-2026-00452'
FROM POLITA p
CROSS JOIN METODA_PLATA m
WHERE p.Nr_Polita = 'POL-2026-002' AND m.Denumire = 'Ordin de Plata'
  AND NOT EXISTS (SELECT 1 FROM PLATA pl WHERE pl.Referinta_Bancara = 'OP-2026-00452');

INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT p.ID_Polita, d.ID_Dauna, m.ID_Metoda, DATE '2026-04-25', 2800.00, 'Despagubire dauna', 'OP-DAUNA-102'
FROM POLITA p
JOIN DOSAR_DAUNA d ON d.ID_Polita = p.ID_Polita AND d.Data_Eveniment = DATE '2026-04-18'
CROSS JOIN METODA_PLATA m
WHERE p.Nr_Polita = 'POL-2026-002' AND m.Denumire = 'Ordin de Plata'
  AND NOT EXISTS (SELECT 1 FROM PLATA pl WHERE pl.Referinta_Bancara = 'OP-DAUNA-102');

-- 14. ISTORIC_STATUS_POLITA
INSERT INTO ISTORIC_STATUS_POLITA (ID_Polita, Stare_Veche, Stare_Noua, Motiv)
SELECT p.ID_Polita, 'In asteptare', 'Activa', 'Confirmare plata prima asigurare'
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-001'
  AND NOT EXISTS (SELECT 1 FROM ISTORIC_STATUS_POLITA i WHERE i.ID_Polita = p.ID_Polita AND i.Motiv = 'Confirmare plata prima asigurare');

INSERT INTO ISTORIC_STATUS_POLITA (ID_Polita, Stare_Veche, Stare_Noua, Motiv)
SELECT p.ID_Polita, 'In asteptare', 'Activa', 'Confirmare transfer bancar'
FROM POLITA p
WHERE p.Nr_Polita = 'POL-2026-002'
  AND NOT EXISTS (SELECT 1 FROM ISTORIC_STATUS_POLITA i WHERE i.ID_Polita = p.ID_Polita AND i.Motiv = 'Confirmare transfer bancar');

-- 15. NOTIFICARE
INSERT INTO NOTIFICARE (ID_Client, Canal, Tip_Notificare, Mesaj, Status)
SELECT c.ID_Client, 'Email', 'Emitere polita', 'Polita dumneavoastra POL-2026-001 a fost emisa cu succes.', 'Trimis'
FROM CLIENT c
WHERE c.CNP_CUI = '1900101223344'
  AND NOT EXISTS (
      SELECT 1 FROM NOTIFICARE n
      WHERE n.ID_Client = c.ID_Client AND n.Mesaj = 'Polita dumneavoastra POL-2026-001 a fost emisa cu succes.'
  );

INSERT INTO NOTIFICARE (ID_Client, Canal, Tip_Notificare, Mesaj, Status)
SELECT c.ID_Client, 'SMS', 'Plata primita', 'Am inregistrat plata aferenta politei POL-2026-002.', 'Trimis'
FROM CLIENT c
WHERE c.CNP_CUI = 'RO12345678'
  AND NOT EXISTS (
      SELECT 1 FROM NOTIFICARE n
      WHERE n.ID_Client = c.ID_Client AND n.Mesaj = 'Am inregistrat plata aferenta politei POL-2026-002.'
  );