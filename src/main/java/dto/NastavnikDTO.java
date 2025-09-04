package dto;

public class NastavnikDTO {
    private Integer id;
    private String username;
    private String zvanje;
    private String odsjek;
    private String ime;
    private String prezime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getZvanje() {
        return zvanje;
    }

    public void setZvanje(String zvanje) {
        this.zvanje = zvanje;
    }

    public String getOdsjek() {
        return odsjek;
    }

    public void setOdsjek(String odsjek) {
        this.odsjek = odsjek;
    }

    @Override
    public String toString() {
        return username;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }
}
