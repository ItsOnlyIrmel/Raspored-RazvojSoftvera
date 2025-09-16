package model;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "semestri")
public class Semestar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String naziv;

    @Column(nullable = false)
    private Integer akademska_godina;

    @Column(unique = true, nullable = false)
    private Integer broj; 

    @OneToMany(mappedBy = "semestar")
    private List<Grupa> grupe;

    public void setNaziv(String naziv) {this.naziv = naziv;}
    public String getNaziv(){return this.naziv;}

    public void setAkademskaGodina(Integer godina) {this.akademska_godina = godina;}
    public Integer getId(){return id;}
    @Override
    public String toString() {
    return broj + " - " + naziv;
    }

    public Integer getAkademskaGodina() {
        return akademska_godina;
    }
    
    public String getTip() {
        return naziv;
    }
    
    public void setTip(String tip) {
        this.naziv = tip;
    }
    
    public Integer getBroj() {
        return broj;
    }
    public void setBroj(Integer broj) {
        this.broj = broj;
    }

    public void setId(Integer id) {this.id = id;}

    public String getSemestarNaziv() {
        return broj + " - " + naziv;
    }

    public int getGodinaStudija() {
        return akademska_godina;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Semestar semestar = (Semestar) o;
        return Objects.equals(id, semestar.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
