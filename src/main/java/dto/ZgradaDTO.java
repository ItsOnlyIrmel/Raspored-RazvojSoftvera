package dto;

public class ZgradaDTO {
    private Integer id;
    private String naziv;

    public ZgradaDTO() {}

    public ZgradaDTO(Integer id, String naziv) {
        this.id = id;
        this.naziv = naziv;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }
}