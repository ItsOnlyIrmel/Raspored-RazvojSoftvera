package model;
import jakarta.persistence.*;

import java.time.LocalTime;

@Entity
public class Raspored {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String dan;
    private LocalTime vrijemePocetka;
    private LocalTime vrijemeKraja;

    @ManyToOne
    private Predmet predmet;

    @ManyToOne
    private Sala sala;

    @ManyToOne
    private Grupa grupa;

    @ManyToOne
    private Nastavnik nastavnik;

    public void setDan(String dan) {this.dan = dan;}

    public void setVrijemePocetka(LocalTime pocetak) {this.vrijemePocetka = pocetak;}

    public void setVrijemeKraja(LocalTime kraj) {this.vrijemeKraja = kraj;}

    public void setPredmet(Predmet predmet) {this.predmet = predmet;}

    public void setSala(Sala sala) {this.sala = sala;}

    public void setGrupa(Grupa grupa) {this.grupa = grupa;}

    public void setNastavnik(Nastavnik nastavnik) {this.nastavnik = nastavnik;}
}
