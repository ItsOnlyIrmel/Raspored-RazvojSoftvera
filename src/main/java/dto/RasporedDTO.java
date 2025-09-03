package dto;

import model.TipGrupe;

import java.time.LocalTime;
import java.time.LocalDate;


public class RasporedDTO {
    private Integer id;
    private String dan;
    private LocalTime vrijemePocetka;
    private LocalTime vrijemeKraja;
    private TipGrupe tipCasa;

    private PredmetDTO predmet;
    private SalaDTO sala;
    private GrupaDTO grupa;
    private NastavnikDTO nastavnik;

    private Integer predmetId;
    private Integer salaId;
    private Integer grupaId;
    private Integer nastavnikId;

    private String nazivPredmeta;
    private String oznakaGrupe;
    private String nazivSale;
    private String usernameNastavnika;
    private int akademskaGodina;

    public Integer getId() { return id; }
    public String getDan() { return dan; }
    public LocalTime getVrijemePocetka() { return vrijemePocetka; }
    public LocalTime getVrijemeKraja() { return vrijemeKraja; }
    public TipGrupe getTipCasa() { return tipCasa; }
    public PredmetDTO getPredmet() { return predmet; }
    public SalaDTO getSala() { return sala; }
    public GrupaDTO getGrupa() { return grupa; }
    public NastavnikDTO getNastavnik() { return nastavnik; }
    public Integer getPredmetId() { return predmetId; }
    public Integer getSalaId() { return salaId; }
    public Integer getGrupaId() { return grupaId; }
    public Integer getNastavnikId() { return nastavnikId; }
    public String getNazivPredmeta() { return nazivPredmeta; }
    public String getOznakaGrupe() { return oznakaGrupe; }
    public String getNazivSale() { return nazivSale; }
    public String getUsernameNastavnika() { return usernameNastavnika; }


    public void setId(Integer id) { this.id = id; }
    public void setDan(String dan) { this.dan = dan; }
    public void setVrijemePocetka(LocalTime vrijemePocetka) { this.vrijemePocetka = vrijemePocetka; }
    public void setVrijemeKraja(LocalTime vrijemeKraja) { this.vrijemeKraja = vrijemeKraja; }
    public void setTipCasa(TipGrupe tipCasa) { this.tipCasa = tipCasa; }
    public void setPredmet(PredmetDTO predmet) { this.predmet = predmet; }
    public void setSala(SalaDTO sala) { this.sala = sala; }
    public void setGrupa(GrupaDTO grupa) { this.grupa = grupa; }
    public void setNastavnik(NastavnikDTO nastavnik) { this.nastavnik = nastavnik; }
    public void setPredmetId(Integer predmetId) { this.predmetId = predmetId; }
    public void setSalaId(Integer salaId) { this.salaId = salaId; }
    public void setGrupaId(Integer grupaId) { this.grupaId = grupaId; }
    public void setNastavnikId(Integer nastavnikId) { this.nastavnikId = nastavnikId; }
    public void setNazivPredmeta(String nazivPredmeta) { this.nazivPredmeta = nazivPredmeta; }
    public void setOznakaGrupe(String oznakaGrupe) { this.oznakaGrupe = oznakaGrupe; }
    public void setNazivSale(String nazivSale) { this.nazivSale = nazivSale; }
    public void setUsernameNastavnika(String usernameNastavnika) { this.usernameNastavnika = usernameNastavnika; }

    public int getAkademskaGodina() {
        return akademskaGodina;
    }

    public void setAkademskaGodina(int akademskaGodina) {
        this.akademskaGodina = akademskaGodina;
    }
}
