package model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name="rezervacije")
public class Rezervacija {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private LocalDate datum;

    @Column(nullable = false)
    private LocalTime vrijeme_pocetka;

    @Column(nullable = false)
    private LocalTime vrijeme_kraja;

    @Column(nullable = false)
    private String svrha;

    @ManyToOne
    private Sala sala;

    @ManyToOne
    private Nastavnik nastavnik;

    public Integer getId() { return id; }
    public void setDatum(LocalDate datum) { this.datum = datum; }
    public void setVrijemePocetka(LocalTime vrijeme_pocetka) { this.vrijeme_pocetka = vrijeme_pocetka; }
    public void setVrijemeKraja(LocalTime vrijemeKraja) { this.vrijeme_kraja = vrijemeKraja; }
    public void setSvrha(String svrha) { this.svrha = svrha; }
    public void setSala(Sala sala) { this.sala = sala; }
    public void setNastavnik(Nastavnik nastavnik) { this.nastavnik = nastavnik; }

    public LocalDate getDatum() { return datum; }
    public LocalTime getVrijemePocetka() { return vrijeme_pocetka; }
    public LocalTime getVrijemeKraja() { return vrijeme_kraja; }
    public String getSvrha() { return svrha; }
    public Sala getSala() { return sala; }
    public Nastavnik getNastavnik() { return nastavnik; }

    @Override
    public String toString() {
        return datum + " " + vrijeme_pocetka + "-" + vrijeme_kraja + " | " + sala.getNaziv() + " | " + svrha;
    }
}
