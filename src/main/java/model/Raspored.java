package model;
import jakarta.persistence.*;

import java.net.ProtocolFamily;
import java.time.LocalTime;

@Entity
@Table(name = "raspored")
public class Raspored {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String dan;
    @Column(name = "vrijeme_pocetka", nullable = false)
    private LocalTime vrijemePocetka;

    @Column(name = "vrijeme_kraja", nullable = false)
    private LocalTime vrijemeKraja;

    @Enumerated(EnumType.STRING)
    @Column(name = "tip_casa", nullable = false)
    private TipGrupe tipCasa;

//    @ManyToOne
//    private Predmet predmet;

    @ManyToOne
    private Sala sala;

    @ManyToOne
    private Grupa grupa;

//    @ManyToOne
//    private Nastavnik nastavnik;

    public void setDan(String dan) {this.dan = dan;}

    public void setVrijemePocetka(LocalTime pocetak) {this.vrijemePocetka = pocetak;}

    public void setVrijemeKraja(LocalTime kraj) {this.vrijemeKraja = kraj;}

    //public void setPredmet(Predmet predmet) {this.predmet = predmet;}

    public void setSala(Sala sala) {this.sala = sala;}

    public void setGrupa(Grupa grupa) {this.grupa = grupa;}

   // public void setNastavnik(Nastavnik nastavnik) {this.nastavnik = nastavnik;}

    public void setTipCasa(TipGrupe tipCasa) {this.tipCasa = tipCasa;}

    public String getDan() {
        return dan;
    }
//
//    public Predmet getPredmet() {
//        return predmet;
//    }

    public Sala getSala() {
        return sala;
    }

    public LocalTime getVrijemePocetka() {
        return vrijemePocetka;
    }
    public LocalTime getVrijemeKraja() {
        return vrijemeKraja;
    }


    public Grupa getGrupa() {
        return grupa;
    }

    public TipGrupe getTipCasa() {
        return tipCasa;
    }

    //public Nastavnik getNastavnik() { return nastavnik; }

    public Integer getId() {return this.id;}
}
