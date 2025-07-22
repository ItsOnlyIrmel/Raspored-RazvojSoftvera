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



    // Getteri i Setteri...

    public void setOznaka(String oznaka) {this.oznaka = oznaka;}
    public void setTip(TipGrupe tip) {this.tip = tip;}
    public void setSemestar(Semestar semestar) {this.semestar = semestar;}
    // UKLONJENO: setPredmet i setNastavnik

    public Integer getId() { return id; }
    public String getOznaka() { return oznaka; }
    public TipGrupe getTip() { return tip; }
    public Semestar getSemestar() { return semestar; }
    // UKLONJENO: getNastavnik i getPredmet

    @Override
    public String toString() {
        // Ažuriran toString da ne koristi predmet
        return oznaka + " [" + tip + "], " + semestar.toString();
    }
}