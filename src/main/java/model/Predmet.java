package model;

import jakarta.persistence.*;

import javax.swing.*;
import java.util.*;

@Entity
@Table(name="predmeti")
public class Predmet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String naziv;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "semestar_id", nullable = false)
    private Semestar semestar;


    @ManyToMany
    @JoinTable(
            name = "predmet_usmjerenje",
            joinColumns = @JoinColumn(name = "predmet_id"),
            inverseJoinColumns = @JoinColumn(name = "usmjerenje_id")
    )
    private List<Usmjerenje> usmjerenja = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "predmet_nastavnik",
            joinColumns = @JoinColumn(name = "predmet_id"),
            inverseJoinColumns = @JoinColumn(name = "nastavnik_id")
    )
    private Set<Nastavnik> nastavnici = new HashSet<>();


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public Semestar getSemestar() {
        return semestar;
    }

    public void setSemestar(Semestar semestar) {
        this.semestar = semestar;
    }

    public List<Usmjerenje> getUsmjerenja() {return this.usmjerenja;}

    public Set<Nastavnik> getNastavnici() {
        return nastavnici;
    }

    @Override
    public String toString() {
        return naziv + " (semestar " + semestar + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Predmet predmet = (Predmet) o;
        return Objects.equals(id, predmet.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public Usmjerenje getPrimarnoUsmjerenje() {
        if (usmjerenja != null && !usmjerenja.isEmpty()) {
            return usmjerenja.get(0);
        }
        return null;
    }

}
