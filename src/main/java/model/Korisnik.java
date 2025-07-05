package model;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
//@DiscriminatorColumn(name = "uloga", discriminatorType = DiscriminatorType.STRING)
@Table(name = "korisnici")
public abstract class Korisnik {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Integer id;

    protected String username;
    protected String password;
    protected String uloga;
    public Korisnik() {}

    public Korisnik(Integer id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }
    public Korisnik(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public abstract String getUloga();

    public void setUloga(String uloga) {
        this.uloga = uloga;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Integer getID() {return id;}
    public void setUsername(String s) {this.username = s;}
    public void setPassword(String s) {this.password = s;}

}
