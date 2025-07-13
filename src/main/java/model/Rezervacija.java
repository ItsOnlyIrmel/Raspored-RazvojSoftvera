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

    private LocalDate datum;
    @Column(name="vrijeme_pocetka", nullable=false)
    private LocalTime vrijemePocetka;
    @Column(name="vrijeme_kraja", nullable=false)
    private LocalTime vrijemeKraja;
    private String svrha;

    @ManyToOne
    private Sala sala;

    @ManyToOne
    private Nastavnik nastavnik;

    // Getteri i setteri...
    public Integer getId() { return id; }
    public void setDatum(LocalDate datum) { this.datum = datum; }
    public void setVrijemePocetka(LocalTime vrijemePocetka) { this.vrijemePocetka = vrijemePocetka; }
    public void setVrijemeKraja(LocalTime vrijemeKraja) { this.vrijemeKraja = vrijemeKraja; }
    public void setSvrha(String svrha) { this.svrha = svrha; }
    public void setSala(Sala sala) { this.sala = sala; }
    public void setNastavnik(Nastavnik nastavnik) { this.nastavnik = nastavnik; }

    public LocalDate getDatum() { return datum; }
    public LocalTime getVrijemePocetka() { return vrijemePocetka; }
    public LocalTime getVrijemeKraja() { return vrijemeKraja; }
    public String getSvrha() { return svrha; }
    public Sala getSala() { return sala; }
    public Nastavnik getNastavnik() { return nastavnik; }

    @Override
    public String toString() {
        return datum + " " + vrijemePocetka + "-" + vrijemeKraja + " | " + sala.getNaziv() + " | " + svrha;
    }
}
