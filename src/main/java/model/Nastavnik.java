package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("nastavnik")
public class Nastavnik extends Korisnik {

    public Nastavnik() {
        super();
    }

    public Nastavnik(String username, String password) {
        super(username, password);
    }

    @Override
    public String getUloga() {
        return "nastavnik";
    }
    public String getUsername(){
        return username;
    }
}
//id nasljedjujemo iz korisnik zato ovdje nema