package dto;

public class UsmjerenjeDTO {
    private Integer id;
    private String naziv;

    public UsmjerenjeDTO() {}

    public UsmjerenjeDTO(Integer id, String naziv) {
        this.id = id;
        this.naziv = naziv;
    }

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

    @Override
    public String toString() {
        return naziv; // Koristi se u ComboBox-ovima za prikaz naziva
    }
}
