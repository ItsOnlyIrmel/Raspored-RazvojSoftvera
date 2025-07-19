package model;
import jakarta.persistence.*;

@Entity
@Table(name = "grupe")
public class Grupa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String oznaka;

    @Enumerated(EnumType.STRING)
    private TipGrupe tip; // Enum: PREDAVANJA, AUDITORNE, LABORATORIJSKE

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

    public void setPredmet(Predmet predmet) {this.predmet = predmet;}

    public void setSemestar(Semestar semestar) {this.semestar = semestar;}

    public void setNastavnik(Nastavnik nastavnik) {this.nastavnik = nastavnik;}


    public Integer getId() {
        return id;
    }

    public String getOznaka() {
        return oznaka;
    }
    

    @Override
    public String toString() {
     return oznaka + " [" + tip + "], " + predmet;
    }


    public TipGrupe getTip() {
        return tip;
    }

    public Predmet getPredmet() {
        return predmet;
    }

    public Semestar getSemestar() {
        return semestar;
    }

    public Nastavnik getNastavnik() {
        return nastavnik;
    }

}
