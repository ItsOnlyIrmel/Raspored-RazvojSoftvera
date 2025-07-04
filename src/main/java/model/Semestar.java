package model;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Semestar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String naziv;
    private String akademskaGodina;

    @OneToMany(mappedBy = "semestar")
    private List<Grupa> grupe;

    public void setNaziv(String naziv) {this.naziv = naziv;}

    public void setAkademskaGodina(String godina) {this.akademskaGodina = godina;}
}
