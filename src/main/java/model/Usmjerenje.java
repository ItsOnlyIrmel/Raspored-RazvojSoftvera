package model;
import jakarta.persistence.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usmjerenja")
public class Usmjerenje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String naziv;

    @ManyToMany(mappedBy = "usmjerenja")
    private List<Predmet> predmeti = new ArrayList<>();

    public List<Predmet> getPredmeti() {return this.predmeti;}

    public void setNaziv(String naziv) {this.naziv = naziv;}

    public String getNaziv() {return this.naziv;}

    public void setId(Integer id) {this.id = id;}
    public int getId() {
        return id;
    }
    @Override
    public String toString() {
    return naziv;  
    }

}
