package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("nastavnik")
@Table(name = "nastavnici")
public class Nastavnik extends Korisnik {
    private String zvanje;
    private String odsjek;

    public Nastavnik() {
        super();
        setUloga(getUloga());
    }

    public Nastavnik(String username, String password) {
        super(username, password);
    }
    public Nastavnik(String username, String password,String zvanje,String odsjek) {
        super(username, password);
        this.zvanje=zvanje;
        this.odsjek=odsjek;
        setUloga(getUloga());
    }

    @Override
    public String getUloga() {
        return "nastavnik";
    }
    public String getUsername(){
        return username;
    }
    public Integer getId(){return id;}
    public String getZvanje(){return zvanje;};
    public void setZvanje(String zvanje){this.zvanje=zvanje;};
    public String getOdsjek(){return odsjek;};
    public void setOdsjek(String odsjek){this.odsjek=odsjek;}
    @Override
    public String toString() {
        return username;
    }

}
//id nasljedjujemo iz korisnik zato ovdje nema