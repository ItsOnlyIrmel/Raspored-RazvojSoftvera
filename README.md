# 📘 Projekat Razvoj Softvera

## 📝 Opis
Projekat predstavlja implementaciju **dinamičkog rasporeda časova i termina za fakultet**.

Postoje **3 različite uloge** kojima se na osnovu login logike omogućava pristup i upravljanje funkcionalnostima:

- **👨‍💼 Prodekan** – zadužen za unos prostorija, grupa, semestara, predmeta te termina u raspored.
- **👨‍🏫 Nastavnik** – zadužen za rezervacije različitih svrha, kao i generisanje mjesečnog izvještaja o nastavi.
- **👩‍🎓 Student (neregistrovani korisnik)** – ima mogućnost pregleda rasporeda i kombinovanog filtriranja.

- Korisniku je omogućena promjena teme.
### Prodekan panel
![Prodekan Panel](slike/slika1.png)

![Prodekan Panel](slike/slika2.png)
---

## ⚙️ Funkcionalnosti
Projekat je implementiran uz pomoć:
- **IntelliJ IDEA**
- **Maven plugina i dependency-ja**
- **H2 baze podataka** i **web servera**

Struktura projekta organizovana je u više slojeva:

- **Model entiteti**: Raspored, Nastavnik, Rezervacija, ...
- **DAO sloj**: omogućava osnovne pristupe i upite ka bazi (`RasporedDAO`, `ProdekanDAO`, ...).
- **DTO sloj**: poveznica između DAO fajlova i front-end logike (`RezervacijaDTO`, `PredmetDTO`, ...).
- **Service sloj**: implementira većinu funkcija koje izvršavaju transakcije u bazi (`ProdekanService`, ...).
- **Controller i Mapper sloj**: dodatni sloj za čišći kod i sigurnost (`RasporedController`).

U paketu **`org.example`** nalaze se test fajlovi za unos pojedinačnih entiteta u bazu (npr. `Nastavnik`).  
Jedan od njih je **`TestZaTermin`**, koji sadrži osnovne podatke za testiranje kompletnog projekta.

Konfiguracije Mavena i Java projekta (**JDBC drajver, MySQL i H2 pluginovi**) nalaze se u fajlovima **`pom.xml`** i **`persistence.xml`**.

➡️ Projekat osigurava da korisnici imaju pristup samo podacima koji su smisleni za njihovu ulogu.  
Na primjer: prilikom unosa termina i odabira predmeta, u polju **Semestri** učitavaju se samo oni semestri u kojima je predmet definisan.  
Brisanje entiteta sa više veza nije dozvoljeno dok se sve veze ručno ne uklone od strane korisnika.

---

## 🚀 Uputstvo za pokretanje

1. **Unos testnih podataka**
    - U IntelliJ-u otvoriti **Maven postavke** (ikonica desno).
    - Odabrati **plugins → antrun:run** i pokrenuti.
    - Baza će se iz foldera projekta prebaciti u HOME folder i bit će spremna za upotrebu.
   
2. **Pokretanje osnovnog dijela programa (Login Screen)**
    - Pokrenuti fajl: `src/main/java/org/example/Main.java`

3. **Pokretanje H2 baze podataka i Maven Web Servera**
    - U IntelliJ-u otvoriti **Maven postavke** (ikonica desno).
    - Odabrati **plugins → exec:java** i pokrenuti.
    - U terminalu će se pojaviti **hyperlink** do web servera. Klikom na njega otvara se GUI u browseru.

---
