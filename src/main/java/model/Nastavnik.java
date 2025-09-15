package model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@DiscriminatorValue("nastavnik")
public class Nastavnik extends Korisnik {
    private String zvanje;
    private String odsjek;

    @Column(nullable = false)
    private String ime;

    @Column(nullable = false)
    private String prezime;

    @ManyToMany(mappedBy = "nastavnici", fetch = FetchType.LAZY)
    private Set<Predmet> predmeti = new HashSet<>();

    public Nastavnik() {
        super();

    }

    public Nastavnik(String username, String password) {
        super(username, password);
    }
    public Nastavnik(String username, String password,String zvanje,String odsjek) {
        super(username, password);
        this.zvanje=zvanje;
        this.odsjek=odsjek;
    }


    @Override
    public String getUloga() {
        return "nastavnik";
    }

    public Integer getId(){return id;}
    public String getZvanje(){return zvanje;};
    public void setZvanje(String zvanje){this.zvanje=zvanje;};
    public String getOdsjek(){return odsjek;};
    public void setOdsjek(String odsjek){this.odsjek=odsjek;}
    public Set<Predmet> getPredmeti() {
        return predmeti;
    }

    @Override
    public String toString() {
        return ime + " " + prezime + ", " + zvanje;
    }


    public void setId(Integer nastavnikId) {this.id = nastavnikId;}

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }
}
