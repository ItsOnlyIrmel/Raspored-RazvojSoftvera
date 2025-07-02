package model;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "uloga", discriminatorType = DiscriminatorType.STRING)
@Table(name = "korisnici")
public abstract class Korisnik {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Integer id;

    protected String username;
    protected String password;

    public Korisnik() {}

    public Korisnik(Integer id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public abstract String getUloga();

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
