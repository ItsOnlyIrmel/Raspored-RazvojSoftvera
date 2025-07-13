package dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class RezervacijaDTO {
    private Integer id;
    private LocalDate datum;
    private LocalTime vrijeme_pocetka;
    private LocalTime vrijeme_kraja;
    private String svrha;
    private Integer nastavnikId;
    private Integer salaId;

    public RezervacijaDTO() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public LocalDate getDatum() { return datum; }
    public void setDatum(LocalDate datum) { this.datum = datum; }

    public LocalTime getVrijemePocetka() { return vrijeme_pocetka; }
    public void setVrijemePocetka(LocalTime vrijemePocetka) { this.vrijeme_pocetka = vrijemePocetka; }

    public LocalTime getVrijemeKraja() { return vrijeme_kraja; }
    public void setVrijemeKraja(LocalTime vrijemeKraja) { this.vrijeme_kraja = vrijemeKraja; }

    public String getSvrha() { return svrha; }
    public void setSvrha(String svrha) { this.svrha = svrha; }

    public Integer getNastavnikId() { return nastavnikId; }
    public void setNastavnikId(Integer nastavnikId) { this.nastavnikId = nastavnikId; }

    public Integer getSalaId() { return salaId; }
    public void setSalaId(Integer salaId) { this.salaId = salaId; }

    @Override
    public String toString() {
        return datum + " " + vrijeme_pocetka + "-" + vrijeme_kraja + " | " + svrha + " (sala: " + salaId + ")";
    }

}
