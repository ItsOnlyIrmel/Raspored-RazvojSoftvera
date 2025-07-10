package dto;

import model.Usmjerenje;

import java.util.List;

public class PredmetDTO {
    private Integer id;
    private String naziv;
    private int semestar;
    private List<String> usmjerenja;

    public PredmetDTO(Integer id, String naziv, int semestar, List<String> usmjerenja) {
        this.id = id;
        this.naziv = naziv;
        this.semestar = semestar;
        this.usmjerenja = usmjerenja;
    }

    public PredmetDTO() {
    }

    public Integer getId() { return id; }
    public String getNaziv() { return naziv; }
    public int getSemestar() { return semestar; }
    public List<String> getUsmjerenja() { return usmjerenja; }

    public void setId(Integer id) { this.id = id; }
    public void setNaziv(String naziv) { this.naziv = naziv; }
    public void setSemestar(int semestar) { this.semestar = semestar; }
    public void setUsmjerenja(List<String> usmjerenja) { this.usmjerenja = usmjerenja; }

    @Override
    public String toString() {
        return naziv + " (sem. " + semestar + ")";
    }
}
