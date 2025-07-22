package model;

import jakarta.persistence.*;

import java.util.Set;

@Entity
@DiscriminatorValue("nastavnik")
@Table(name = "nastavnici")
public class Nastavnik extends Korisnik {
    private String zvanje;
    private String odsjek;

    @ManyToMany(fetch = FetchType.LAZY) // LAZY je preporučen za performanse
    @JoinTable(
            name = "nastavnik_predmet", // Ime vaše pomoćne (join) tabele
            joinColumns = @JoinColumn(name = "nastavnik_id"),
            inverseJoinColumns = @JoinColumn(name = "predmet_id")
    )
    private Set<Predmet> predmeti;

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
        return username;
    }


}
