package dto;

public class SemestarDTO {
    private Integer id;
    private String naziv;
    private Integer akademskaGodina;
    private Integer broj;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public Integer getAkademskaGodina() {
        return akademskaGodina;
    }

    public void setAkademskaGodina(Integer akademskaGodina) {
        this.akademskaGodina = akademskaGodina;
    }

    public Integer getBroj() {
        return broj;
    }

    public void setBroj(Integer broj) {
        this.broj = broj;
    }
}
