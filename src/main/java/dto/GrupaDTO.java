package dto;

import model.Nastavnik;
import model.Predmet;
import model.Semestar;
import model.TipGrupe;


public class GrupaDTO {
    private Integer id;
    private String oznaka;
    private TipGrupe tip; // Enum: PREDAVANJA, AUDITORNE, LABORATORIJSKE
    private Predmet predmet;
    private Semestar semestar;
    private Nastavnik nastavnik;
    private Integer brojStudenata;

    public void setId(Integer id){this.id = id;}

    public void setOznaka(String oznaka) {this.oznaka = oznaka;}

    public void setTip(TipGrupe tip) {this.tip = tip;}

    public void setPredmet(Predmet predmet) {this.predmet = predmet;}

    public void setSemestar(Semestar semestar) {this.semestar = semestar;}

    public void setNastavnik(Nastavnik nastavnik) {this.nastavnik = nastavnik;}

    public void setBrojStudenata(Integer brojStudenata) {this.brojStudenata = brojStudenata;}


    public Integer getId() {
        return id;
    }

    public String getOznaka() {
        return oznaka;
    }

    public TipGrupe getTip() {
        return tip;
    }

    public Predmet getPredmet() {
        return predmet;
    }

    public Semestar getSemestar() {
        return semestar;
    }

    public Nastavnik getNastavnik() {
        return nastavnik;
    }

    public Integer getBrojStudenata() {return brojStudenata;}

    @Override
    public String toString() {
        return oznaka;
    }

}
