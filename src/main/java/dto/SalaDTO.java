package dto;

public class SalaDTO {
    private Integer id;
    private String naziv;
    private Integer zgradaId;
    private String zgradaNaziv;
    private int kapacitet;

    public SalaDTO() {}

    public SalaDTO(Integer id, String naziv, Integer zgradaId, String zgradaNaziv) {
        this.id = id;
        this.naziv = naziv;
        this.zgradaId = zgradaId;
        this.zgradaNaziv = zgradaNaziv;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    public Integer getZgradaId() { return zgradaId; }
    public void setZgradaId(Integer zgradaId) { this.zgradaId = zgradaId; }

    public String getZgradaNaziv() { return zgradaNaziv; }
    public void setZgradaNaziv(String zgradaNaziv) { this.zgradaNaziv = zgradaNaziv; }

    public int getKapacitet() {return kapacitet;}
    public void setKapacitet(int kapacitet) {this.kapacitet = kapacitet;}
}
