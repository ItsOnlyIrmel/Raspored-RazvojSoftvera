package model;

import jakarta.persistence.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name="predmeti")
public class Predmet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String naziv;

    private int semestar;


    @ManyToMany
    @JoinTable(
            name = "predmet_usmjerenje",
            joinColumns = @JoinColumn(name = "predmet_id"),
            inverseJoinColumns = @JoinColumn(name = "usmjerenje_id")
    )
    private List<Usmjerenje> usmjerenja = new ArrayList<>();

//    @OneToMany(mappedBy = "predmet", cascade = CascadeType.ALL)
//    private List<Grupa> grupe;

    @ManyToMany(mappedBy = "predmeti") // 'mappedBy' ukazuje da je veza definisana u Nastavnik klasi
    private Set<Nastavnik> nastavnici;

//    // Getteri i setteri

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

    public int getSemestar() {
        return semestar;
    }

    public void setSemestar(int semestar) {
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

}
