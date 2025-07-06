-- 1. Korisnici (osnovna tabela)
CREATE TABLE korisnici (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    uloga ENUM('prodekan', 'nastavnik', 'student') NOT NULL
);

-- 2. Nastavnici
CREATE TABLE nastavnici (
    id INT PRIMARY KEY,
    zvanje VARCHAR(100),
    odsjek VARCHAR(100),
    FOREIGN KEY (id) REFERENCES korisnici(id) ON DELETE CASCADE
);

-- 3. Prodekani
CREATE TABLE prodekani (
    id INT PRIMARY KEY,
    FOREIGN KEY (id) REFERENCES korisnici(id) ON DELETE CASCADE
);

-- 4. Studenti
CREATE TABLE studenti (
    id INT PRIMARY KEY,
    indeks VARCHAR(50),
    FOREIGN KEY (id) REFERENCES korisnici(id) ON DELETE CASCADE
);

-- 5. Zgrade
CREATE TABLE zgrade (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL
);

-- 6. Sale
CREATE TABLE sale (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL,
    zgrada_id INT,
    FOREIGN KEY (zgrada_id) REFERENCES zgrade(id) ON DELETE CASCADE
);

-- 7. Predmeti
CREATE TABLE predmeti (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL,
    semestar INT NOT NULL
);

-- 8. Usmjerenja
CREATE TABLE usmjerenja (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL
);

-- 9. Veza predmet-usmjerenje (many-to-many)
CREATE TABLE predmet_usmjerenje (
    predmet_id INT NOT NULL,
    usmjerenje_id INT NOT NULL,
    PRIMARY KEY (predmet_id, usmjerenje_id),
    FOREIGN KEY (predmet_id) REFERENCES predmeti(id) ON DELETE CASCADE,
    FOREIGN KEY (usmjerenje_id) REFERENCES usmjerenja(id) ON DELETE CASCADE
);

-- 10. Semestri
CREATE TABLE semestri (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100),
    akademska_godina VARCHAR(20)
);

-- 11. Grupe
CREATE TABLE grupe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    oznaka VARCHAR(50) NOT NULL,
    tip ENUM('PREDAVANJA','AUDITORNE','LABORATORIJSKE') NOT NULL,
    nastavnik_id INT,
    semestar_id INT,
    predmet_id INT,
    FOREIGN KEY (nastavnik_id) REFERENCES nastavnici(id) ON DELETE SET NULL,
    FOREIGN KEY (semestar_id) REFERENCES semestri(id) ON DELETE CASCADE,
    FOREIGN KEY (predmet_id) REFERENCES predmeti(id) ON DELETE CASCADE
);

-- 12. Raspored nastave
CREATE TABLE raspored (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dan VARCHAR(20) NOT NULL,
    vrijeme_pocetka TIME NOT NULL,
    vrijeme_kraja TIME NOT NULL,
    tip_casa ENUM('PREDAVANJA','AUDITORNE','LABORATORIJSKE') NOT NULL,
    predmet_id INT,
    sala_id INT,
    grupa_id INT,
    nastavnik_id INT,
    FOREIGN KEY (predmet_id) REFERENCES predmeti(id) ON DELETE CASCADE,
    FOREIGN KEY (sala_id) REFERENCES sale(id) ON DELETE CASCADE,
    FOREIGN KEY (grupa_id) REFERENCES grupe(id) ON DELETE CASCADE,
    FOREIGN KEY (nastavnik_id) REFERENCES nastavnici(id) ON DELETE CASCADE
);

-- 13. Rezervacije (vanredne aktivnosti)
CREATE TABLE rezervacije (
    id INT AUTO_INCREMENT PRIMARY KEY,
    datum DATE NOT NULL,
    vrijeme_pocetka TIME NOT NULL,
    vrijeme_kraja TIME NOT NULL,
    svrha VARCHAR(200) NOT NULL,
    nastavnik_id INT NOT NULL,
    sala_id INT NOT NULL,
    FOREIGN KEY (nastavnik_id) REFERENCES nastavnici(id) ON DELETE CASCADE,
    FOREIGN KEY (sala_id) REFERENCES sale(id) ON DELETE CASCADE
);

SELECT * FROM korisnici;
INSERT INTO prodekani VALUES (60);
INSERT INTO nastavnici VALUES (4, "Vanredni profesor", "RInformatika");
DELETE FROM zgrade WHERE id = 6;
CREATE DATABASE raspored_db;