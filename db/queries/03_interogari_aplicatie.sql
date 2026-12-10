-- 1. Autentificarea utilizatorilor si incarcarea profilului asociat (LoginFrame / UtilizatorDao)
SELECT u.ID_Utilizator, u.Username, u.Parola_Hash, u.Rol, u.Activ,
       u.ID_Client, u.ID_Agent, u.ID_Expert
FROM UTILIZATOR u
WHERE LOWER(u.Username) = LOWER('admin1') AND u.Activ = TRUE;

-- 2. Politele unui client conectat in portal (ClientPortalFrame / PolitaDao)
SELECT p.ID_Polita, p.Nr_Polita, t.Denumire AS Tip_Asigurare,
       a.Nume || ' ' || a.Prenume AS Agent_Responsabil,
       p.Data_Inceput, p.Data_Expirarii, p.Suma_Asigurata, p.Prima_Asigurare, p.Stare
FROM POLITA p
JOIN TIP_ASIGURARE t ON p.ID_Tip = t.ID_Tip
JOIN AGENT a ON p.ID_Agent = a.ID_Agent
WHERE p.ID_Client = 1
ORDER BY p.Data_Expirarii DESC;

-- 3. Politele intermediate de un anumit agent (AgentFrame / PolitaDao)
SELECT p.ID_Polita, p.Nr_Polita,
       c.Nume || ' ' || c.Prenume_Firma AS Client,
       t.Denumire AS Tip_Asigurare,
       p.Data_Emiterii, p.Data_Expirarii, p.Prima_Asigurare, p.Stare
FROM POLITA p
JOIN CLIENT c ON p.ID_Client = c.ID_Client
JOIN TIP_ASIGURARE t ON p.ID_Tip = t.ID_Tip
WHERE p.ID_Agent = 1
ORDER BY p.Data_Emiterii DESC;

-- 4. Dosarele de dauna repartizate unui inspector/expert (ExpertFrame / DosarDaunaDao)
SELECT d.ID_Dauna, p.Nr_Polita,
       c.Nume || ' ' || c.Prenume_Firma AS Asigurat,
       d.Data_Eveniment, d.Data_Inregistrare, d.Descriere,
       d.Suma_Solicitata, d.Suma_Aprobata, d.Stadiu
FROM DOSAR_DAUNA d
JOIN POLITA p ON d.ID_Polita = p.ID_Polita
JOIN CLIENT c ON p.ID_Client = c.ID_Client
WHERE d.ID_Expert = 1
ORDER BY d.Data_Inregistrare ASC;

-- 5. Evaluarea si actualizarea stadiului unui dosar de dauna (ExpertFrame / DosarDaunaDao)
UPDATE DOSAR_DAUNA
SET Suma_Aprobata = 4250.00,
    Stadiu = 'APROBAT'
WHERE ID_Dauna = 3 AND Stadiu IN ('DESCHIS', 'IN_ANALIZA');

-- 6. Polite active care expira in urmatoarele 30 de zile (alerte reinnoire)
SELECT p.Nr_Polita, c.Nume, c.Prenume_Firma, c.Telefon, c.Email,
       t.Denumire AS Tip_Asigurare, p.Data_Expirarii,
       (p.Data_Expirarii - CURRENT_DATE) AS Zile_Ramase
FROM POLITA p
JOIN CLIENT c ON p.ID_Client = c.ID_Client
JOIN TIP_ASIGURARE t ON p.ID_Tip = t.ID_Tip
WHERE p.Stare = 'ACTIVA'
  AND p.Data_Expirarii BETWEEN CURRENT_DATE AND (CURRENT_DATE + INTERVAL '30 days')
ORDER BY p.Data_Expirarii ASC;

-- 7. Actualizarea automata a politelor ajunse la termen
UPDATE POLITA
SET Stare = 'EXPIRATA'
WHERE Stare = 'ACTIVA' AND Data_Expirarii < CURRENT_DATE;

-- 8. Inregistrarea modificarii de stare in jurnalul de audit (ISTORIC_STATUS_POLITA)
INSERT INTO ISTORIC_STATUS_POLITA (ID_Polita, Stare_Veche, Stare_Noua, Data_Ora, Motiv)
VALUES (2, 'ACTIVA', 'REZILIATA', CURRENT_TIMESTAMP, 'Reziliere la cererea clientului');

-- 9. Calculul automat al comisionului la emiterea unei polite (COMISION)
INSERT INTO COMISION (ID_Polita, Procent_Aplicat, Suma_Comision, Data_Calcul, Stare_Plata)
SELECT p.ID_Polita,
       a.Procent_Comision,
       ROUND(p.Prima_Asigurare * (a.Procent_Comision / 100.0), 2),
       CURRENT_DATE,
       'IN_ASTEPTARE'
FROM POLITA p
JOIN AGENT a ON p.ID_Agent = a.ID_Agent
WHERE p.ID_Polita = 5;

-- 10. Situatia comisioanelor totale si neachitate pe fiecare agent (COMISION + AGENT)
SELECT a.ID_Agent, a.Cod_Licenta,
       a.Nume || ' ' || a.Prenume AS Agent,
       COUNT(c.ID_Comision) AS Nr_Comisioane,
       COALESCE(SUM(c.Suma_Comision), 0) AS Total_Comisioane,
       COALESCE(SUM(CASE WHEN c.Stare_Plata = 'IN_ASTEPTARE' THEN c.Suma_Comision ELSE 0 END), 0) AS De_Achitat
FROM AGENT a
LEFT JOIN POLITA p ON a.ID_Agent = p.ID_Agent
LEFT JOIN COMISION c ON p.ID_Polita = c.ID_Polita
GROUP BY a.ID_Agent, a.Cod_Licenta, a.Nume, a.Prenume
ORDER BY Total_Comisioane DESC;

-- 11. Verificarea cotei totale a beneficiarilor pe polita (BENEFICIAR)
SELECT p.Nr_Polita,
       COUNT(b.ID_Beneficiar) AS Nr_Beneficiari,
       COALESCE(SUM(b.Procent_Beneficiu), 0) AS Procent_Total_Alocat
FROM POLITA p
LEFT JOIN BENEFICIAR b ON p.ID_Polita = b.ID_Polita
GROUP BY p.ID_Polita, p.Nr_Polita
HAVING COALESCE(SUM(b.Procent_Beneficiu), 0) <> 100
   AND COUNT(b.ID_Beneficiar) > 0;

-- 12. Bunurile asigurate si raportul dintre suma asigurata si valoarea estimata (BUN_ASIGURAT + POLITA)
SELECT p.Nr_Polita, b.Tip_Bun, b.Descriere, b.Serie_Identificare,
       b.Valoare_Estimata, p.Suma_Asigurata,
       ROUND((p.Suma_Asigurata / NULLIF(b.Valoare_Estimata, 0)) * 100, 2) AS Grad_Acoperire_Procent
FROM BUN_ASIGURAT b
JOIN POLITA p ON b.ID_Polita = p.ID_Polita
WHERE p.Stare = 'ACTIVA';

-- 13. Bilantul financiar pe tip de asigurare: prime incasate vs. despagubiri platite (PLATA + TIP_ASIGURARE)
SELECT t.Denumire AS Tip_Asigurare,
       COALESCE(SUM(CASE WHEN pl.Tip_Plata = 'PRIMA_ASIGURARE' THEN pl.Suma ELSE 0 END), 0) AS Total_Prime_Incasate,
       COALESCE(SUM(CASE WHEN pl.Tip_Plata = 'DESPAGUBIRE_DAUNA' THEN pl.Suma ELSE 0 END), 0) AS Total_Despagubiri_Platite,
       COALESCE(SUM(CASE WHEN pl.Tip_Plata = 'PRIMA_ASIGURARE' THEN pl.Suma ELSE -pl.Suma END), 0) AS Sold_Net
FROM TIP_ASIGURARE t
LEFT JOIN POLITA p ON t.ID_Tip = p.ID_Tip
LEFT JOIN PLATA pl ON p.ID_Polita = pl.ID_Polita AND pl.Tip_Plata IN ('PRIMA_ASIGURARE', 'DESPAGUBIRE_DAUNA')
GROUP BY t.ID_Tip, t.Denumire
ORDER BY Sold_Net DESC;

-- 14. Polite active cu restante la plata primei de asigurare (POLITA + PLATA)
SELECT p.ID_Polita, p.Nr_Polita,
       c.Nume || ' ' || c.Prenume_Firma AS Client,
       p.Prima_Asigurare,
       COALESCE(SUM(pl.Suma), 0) AS Suma_Achitata,
       (p.Prima_Asigurare - COALESCE(SUM(pl.Suma), 0)) AS Rest_De_Plata
FROM POLITA p
JOIN CLIENT c ON p.ID_Client = c.ID_Client
LEFT JOIN PLATA pl ON p.ID_Polita = pl.ID_Polita AND pl.Tip_Plata = 'PRIMA_ASIGURARE'
WHERE p.Stare = 'ACTIVA'
GROUP BY p.ID_Polita, p.Nr_Polita, c.Nume, c.Prenume_Firma, p.Prima_Asigurare
HAVING COALESCE(SUM(pl.Suma), 0) < p.Prima_Asigurare;

-- 15. Dosare de dauna aprobate care nu au inca plata despagubirii inregistrata (DOSAR_DAUNA + PLATA)
SELECT d.ID_Dauna, p.Nr_Polita,
       c.Nume || ' ' || c.Prenume_Firma AS Client,
       d.Data_Eveniment, d.Suma_Aprobata
FROM DOSAR_DAUNA d
JOIN POLITA p ON d.ID_Polita = p.ID_Polita
JOIN CLIENT c ON p.ID_Client = c.ID_Client
WHERE d.Stadiu = 'APROBAT'
  AND NOT EXISTS (
      SELECT 1
      FROM PLATA pl
      WHERE pl.ID_Dauna = d.ID_Dauna AND pl.Tip_Plata = 'DESPAGUBIRE_DAUNA'
  );

-- 16. Incarcarea documentelor justificative pe un dosar de dauna (DOCUMENT_DAUNA)
SELECT doc.ID_Document, doc.Nume_Fisier, doc.Tip_Document, doc.Cale_Fisier, doc.Data_Incarcare
FROM DOCUMENT_DAUNA doc
WHERE doc.ID_Dauna = 2
ORDER BY doc.Data_Incarcare DESC;

-- 17. Tranzactie ACID pentru aprobarea daunei si inregistrarea platii compensatorii (DOSAR_DAUNA + PLATA)
UPDATE DOSAR_DAUNA
SET Suma_Aprobata = 3500.00,
    Stadiu = 'INCHIS'
WHERE ID_Dauna = 4;

INSERT INTO PLATA (ID_Polita, ID_Dauna, ID_Metoda, Data_Platii, Suma, Tip_Plata, Referinta_Bancara)
SELECT ID_Polita, ID_Dauna, 1, CURRENT_DATE, 3500.00, 'DESPAGUBIRE_DAUNA', 'OP-2026-00984'
FROM DOSAR_DAUNA
WHERE ID_Dauna = 4;

-- 18. Generarea si consultarea notificarilor clientilor (NOTIFICARE + CLIENT)
SELECT n.ID_Notificare, c.Nume || ' ' || c.Prenume_Firma AS Destinatar,
       n.Canal, n.Tip_Notificare, n.Mesaj, n.Data_Trimiterii, n.Status
FROM NOTIFICARE n
JOIN CLIENT c ON n.ID_Client = c.ID_Client
WHERE n.ID_Client = 1
ORDER BY n.Data_Trimiterii DESC;

-- 19. Resetarea parolei unui utilizator din panoul de administrare (UtilizatorPanel / UtilizatorDao)
UPDATE UTILIZATOR
SET Parola_Hash = '$2a$10$exempluHashNouGeneratInJava'
WHERE ID_Utilizator = 3;

-- 20. Cautare dinamica multi-criteriu pentru polite (PolitaPanel)
SELECT p.ID_Polita, p.Nr_Polita,
       c.Nume || ' ' || c.Prenume_Firma AS Client,
       a.Nume || ' ' || a.Prenume AS Agent,
       t.Denumire AS Tip_Asigurare,
       p.Data_Inceput, p.Data_Expirarii, p.Suma_Asigurata, p.Prima_Asigurare, p.Stare
FROM POLITA p
JOIN CLIENT c ON p.ID_Client = c.ID_Client
JOIN AGENT a ON p.ID_Agent = a.ID_Agent
JOIN TIP_ASIGURARE t ON p.ID_Tip = t.ID_Tip
WHERE p.Stare = 'ACTIVA'
  AND (LOWER(p.Nr_Polita) LIKE '%rca%'
       OR LOWER(c.Nume || ' ' || c.Prenume_Firma) LIKE '%popescu%')
ORDER BY p.Data_Expirarii ASC;
