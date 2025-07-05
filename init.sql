
CREATE DATABASE moja_baza;
USE moja_baza;

CREATE TABLE korisnici (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(100),
    uloga ENUM('prodekan', 'nastavnik', 'student') NOT NULL
);

CREATE TABLE Zgrada (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    naziv VARCHAR(100)
);

CREATE TABLE sale (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    naziv VARCHAR(50),
    zgrada_id BIGINT,
    FOREIGN KEY (zgrada_id) REFERENCES Zgrada(id)
);

CREATE TABLE predmeti (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    naziv VARCHAR(100),
    semestar INT
);

CREATE TABLE raspored (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    predmet_id BIGINT,
    sala_id BIGINT,
    nastavnik_id INT,
    dan VARCHAR(20),
    vrijeme_pocetka TIME,
    vrijeme_kraja TIME,
    FOREIGN KEY (predmet_id) REFERENCES predmeti(id),
    FOREIGN KEY (sala_id) REFERENCES sale(id),
    FOREIGN KEY (nastavnik_id) REFERENCES korisnici(id)
);
