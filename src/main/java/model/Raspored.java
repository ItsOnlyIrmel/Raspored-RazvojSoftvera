package model;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.time.LocalDate;

@Entity
@Table(name = "raspored")
public class Raspored {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Transient
    private LocalDate datum;

    @Column(nullable = false)
    private String dan;

    @Column(name = "vrijeme_pocetka", nullable = false)
    private LocalTime vrijeme_pocetka;

    @Column(name = "vrijeme_kraja", nullable = false)
    private LocalTime vrijeme_kraja;

    @Enumerated(EnumType.STRING)
    @Column(name = "tip_casa", nullable = false)
    private TipGrupe tipCasa;

    @ManyToOne
    @JoinColumn(name = "sala_id")
    private Sala sala;

    @ManyToOne
    @JoinColumn(name = "grupa_id")
    private Grupa grupa;

    @ManyToOne
    @JoinColumn(name = "predmet_id")
    private Predmet predmet;

    @ManyToOne
    @JoinColumn(name = "nastavnik_id")
    private Nastavnik nastavnik;

    @Column(nullable = false)
    private int akademskaGodina;

    public LocalDate getDatum() { return datum; }
    public void setDatum(LocalDate datum) { this.datum = datum; }

    public void setDan(String dan) { this.dan = dan; }
    public void setVrijemePocetka(LocalTime pocetak) { this.vrijeme_pocetka = pocetak; }
    public void setVrijemeKraja(LocalTime kraj) { this.vrijeme_kraja = kraj; }
    public void setSala(Sala sala) { this.sala = sala; }
    public void setGrupa(Grupa grupa) { this.grupa = grupa; }
    public void setTipCasa(TipGrupe tipCasa) { this.tipCasa = tipCasa; }
    public void setPredmet(Predmet predmet) { this.predmet = predmet; }
    public void setNastavnik(Nastavnik nastavnik) { this.nastavnik = nastavnik; }

    public Integer getId() { return id; }
    public String getDan() { return dan; }
    public LocalTime getVrijemePocetka() { return vrijeme_pocetka; }
    public LocalTime getVrijemeKraja() { return vrijeme_kraja; }
    public TipGrupe getTipCasa() { return tipCasa; }
    public Sala getSala() { return sala; }
    public Grupa getGrupa() { return grupa; }
    public Predmet getPredmet() { return predmet; }
    public Nastavnik getNastavnik() { return nastavnik; }

    public void setId(Integer id) {this.id = id;}

    public int getAkademskaGodina() {
        return akademskaGodina;
    }

    public void setAkademskaGodina(int akademskaGodina) {
        this.akademskaGodina = akademskaGodina;
    }
}