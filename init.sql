CREATE TABLE korisnici (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(100),
    uloga ENUM('prodekan', 'nastavnik', 'student') NOT NULL
);

CREATE TABLE sale (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100),
    zgrada VARCHAR(100)
);

CREATE TABLE predmeti (
    id INT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100),
    semestar INT
);

CREATE TABLE raspored (
    id INT AUTO_INCREMENT PRIMARY KEY,
    predmet_id INT,
    sala_id INT,
    nastavnik_id INT,
    dan VARCHAR(20),
    vrijeme_pocetka TIME,
    vrijeme_kraja TIME,
    FOREIGN KEY (predmet_id) REFERENCES predmeti(id),
    FOREIGN KEY (sala_id) REFERENCES sale(id),
    FOREIGN KEY (nastavnik_id) REFERENCES korisnici(id)
);

INSERT INTO korisnici VALUES (null, "mujo", "123", "prodekan");
SELECT * FROM korisnici WHERE username = "mirko" AND password = "123";
SELECT * FROM korisnici;
DELETE FROM korisnici;