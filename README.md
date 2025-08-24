# ProjekatRazvojSoftvera




## Add your files

- [ ] [Create](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#create-a-file) or [upload](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#upload-a-file) files
- [ ] [Add files using the command line](https://docs.gitlab.com/topics/git/add_files/#add-files-to-a-git-repository) or push an existing Git repository with the following command:

```
cd existing_repo
git remote add origin https://gitlab.com/irmel.haskic/projekatrazvojsoftvera.git
git branch -M main
git push -uf origin main
```


## Projekat Raspored Asistent

## Opis

Ovaj projekat je Java desktop aplikacija za upravljanje rasporedom na fakultetu.  
Omogucava:
- Dodavanje nastavnika, prodekana i studenata
- Kreiranje zgrada i sala
- Upravljanje semestrima i usmjerenjima
- Kreiranje predmeta i njihovo povezivanje sa usmjerenjima
- Jednostavan pregled i manipulaciju rasporedom

## Tehnologije

- Java 23
- Maven
- Hibernate 6 (JPA)
- H2 baza podataka (u memoriji i sa web konzolom)
- OpenPDF za generisanje PDF izvjestaja

## 3. Pokretanje projekta

#### 1. U IDE-u (IntelliJ/Eclipse) napravi Maven projekat i importuj dependencies.

Pokreni TestZaTermin.java kako bi ubacio pocetne podatke u bazu.

#### 2. Podaci koji se ubacuju:

- Nastavnici: hasan, husejn, omer
- Prodekani: adel, bajro, cemal
- Studenti: amir, sara, nina
- Zgrade: Elektrotehnicki fakultet, Tehnoloski fakultet
- Sale: Amfiteatar 1, Amfiteatar 2 (vezano za zgrade)
- Semestri: 1-8 (4 godine, zimski i ljetni semestar)
- Usmjerenja: RI, AR, TK, EEMS, ESKE
- Predmeti: Programiranje, Baze podataka, Fizika

#### 3. Nakon sto se podaci ubace, mozes pokrenuti glavnu aplikaciju koja koristi ovu bazu.

## 4. Pokretanje web konzole H2

*(maven->provjera-baze->Plugins->exec->exec:java)*
http://127.0.1.1:8082

- JDBC URL: jdbc:h2:~/raspored_db;MODE=MySQL;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE
- Korisnik: rs
- Lozinka: (bez lozinke)
