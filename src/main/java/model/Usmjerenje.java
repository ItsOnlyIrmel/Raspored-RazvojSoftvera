package model;
import jakarta.persistence.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Usmjerenje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String naziv;

    @ManyToMany(mappedBy = "usmjerenja")
    private List<Predmet> predmeti = new ArrayList<>();

    public List<Predmet> getPredmeti() {return this.predmeti;}

    public void setNaziv(String naziv) {this.naziv = naziv;}
}
