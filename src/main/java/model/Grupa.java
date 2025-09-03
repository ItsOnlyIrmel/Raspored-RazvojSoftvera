package model;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "grupe")
public class Grupa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String oznaka;

    @Enumerated(EnumType.STRING)
    private TipGrupe tip; // Enum: PREDAVANJA, AUDITORNE, LABORATORIJSKE

    @Column(nullable = false)
    Integer brojStudenata;

    @ManyToOne
    @JoinColumn(name = "predmet_id")
    private Predmet predmet;

    @ManyToOne
    @JoinColumn(name = "semestar_id")
    private Semestar semestar;

    @ManyToOne
    @JoinColumn(name = "nastavnik_id")
    private Nastavnik nastavnik;

    public void setOznaka(String oznaka) {this.oznaka = oznaka;}
    public void setTip(TipGrupe tip) {this.tip = tip;}
    public void setSemestar(Semestar semestar) {this.semestar = semestar;}
    public void setPredmet(Predmet predmet) {this.predmet = predmet;}
    public void setNastavnik(Nastavnik nastavnik) {this.nastavnik = nastavnik;}
    public void setBrojStudenata(Integer brojStudenata) {this.brojStudenata = brojStudenata;}

    public Integer getId() { return id; }
    public String getOznaka() { return oznaka; }
    public TipGrupe getTip() { return tip; }
    public Semestar getSemestar() { return semestar; }
    public Predmet getPredmet() {return predmet;}
    public Nastavnik getNastavnik() {return nastavnik;}
    public Integer getBrojStudenata() {return brojStudenata;}
    @Override
    public String toString() {
        return oznaka + " [" + tip + "], " + semestar.toString();
    }

    public void setId(Integer grupaId) {this.id = grupaId;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Grupa grupa = (Grupa) o;
        return Objects.equals(id, grupa.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}