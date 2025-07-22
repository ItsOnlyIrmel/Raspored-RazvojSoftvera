package model;
import jakarta.persistence.*;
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


    // Getteri i Setteri...

    public void setDan(String dan) {this.dan = dan;}
    public void setVrijemePocetka(LocalTime pocetak) {this.vrijemePocetka = pocetak;}
    public void setVrijemeKraja(LocalTime kraj) {this.vrijemeKraja = kraj;}
    public void setSala(Sala sala) {this.sala = sala;}
    public void setGrupa(Grupa grupa) {this.grupa = grupa;}
    public void setTipCasa(TipGrupe tipCasa) {this.tipCasa = tipCasa;}
    public void setPredmet(Predmet predmet) { this.predmet = predmet; } // NOVO
    public void setNastavnik(Nastavnik nastavnik) { this.nastavnik = nastavnik; } // NOVO


    public Integer getId() { return id; }
    public String getDan() { return dan; }
    public LocalTime getVrijemePocetka() { return vrijemePocetka; }
    public LocalTime getVrijemeKraja() { return vrijemeKraja; }
    public TipGrupe getTipCasa() { return tipCasa; }
    public Sala getSala() { return sala; }
    public Grupa getGrupa() { return grupa; }
    public Predmet getPredmet() { return predmet; } // NOVO
    public Nastavnik getNastavnik() { return nastavnik; } // NOVO
}