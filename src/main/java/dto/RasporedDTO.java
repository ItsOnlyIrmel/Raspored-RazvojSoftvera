package dto;

import model.TipGrupe;

import java.time.LocalTime;

public class RasporedDTO {
    private Integer id;
    private String dan;
    private LocalTime vrijemePocetka;
    private LocalTime vrijemeKraja;
    private TipGrupe tipCasa;
    private Integer predmetId;
    private Integer salaId;
    private Integer grupaId;
    private Integer nastavnikId;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getDan() { return dan; }
    public void setDan(String dan) { this.dan = dan; }

    public LocalTime getVrijemePocetka() { return vrijemePocetka; }
    public void setVrijemePocetka(LocalTime vrijemePocetka) { this.vrijemePocetka = vrijemePocetka; }

    public LocalTime getVrijemeKraja() { return vrijemeKraja; }
    public void setVrijemeKraja(LocalTime vrijemeKraja) { this.vrijemeKraja = vrijemeKraja; }

    public TipGrupe getTipCasa() { return tipCasa; }
    public void setTipCasa(TipGrupe tipCasa) { this.tipCasa = tipCasa; }

    public Integer getPredmetId() { return predmetId; }
    public void setPredmetId(Integer predmetId) { this.predmetId = predmetId; }

    public Integer getSalaId() { return salaId; }
    public void setSalaId(Integer salaId) { this.salaId = salaId; }

    public Integer getGrupaId() { return grupaId; }
    public void setGrupaId(Integer grupaId) { this.grupaId = grupaId; }

    public Integer getNastavnikId() { return nastavnikId; }
    public void setNastavnikId(Integer nastavnikId) { this.nastavnikId = nastavnikId; }
}