package model;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "semestri")
public class Semestar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String naziv;
    private String akademska_godina;

    @OneToMany(mappedBy = "semestar")
    private List<Grupa> grupe;

    public void setNaziv(String naziv) {this.naziv = naziv;}


    public void setAkademskaGodina(String godina) {this.akademska_godina = godina;}
    public Integer getId(){return id;}
    @Override
    public String toString() {
        return naziv + " " + akademska_godina;
    }

    public void setBroj(int noviBroj) {
    }
}
