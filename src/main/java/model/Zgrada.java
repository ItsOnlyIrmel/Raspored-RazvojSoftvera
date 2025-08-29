package model;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name="zgrade")
public class Zgrada {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String naziv;

    @OneToMany(mappedBy = "zgrada", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sala> sale;

    public void setNaziv(String nazivZgrade) {this.naziv = nazivZgrade;}
    public String getNaziv(){return this.naziv;}
    public Integer getId(){return this.id;}
    public void setId(Integer id){this.id = id;}
    public void addSala(Sala sala) {
        sala.setZgrada(this);
        this.sale.add(sala);
    }

    @Override
    public String toString(){return naziv;}


}
