package model;

import jakarta.persistence.*;

@Entity
@Table(name="sale")
public class Sala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String naziv;
    private String zgrada;

    // Getteri i setteri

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

    public String getZgrada() {
        return zgrada;
    }

    public void setZgrada(String zgrada) {
        this.zgrada = zgrada;
    }
}
