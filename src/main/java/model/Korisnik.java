package model;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "uloga", discriminatorType = DiscriminatorType.STRING)
@Table(name = "korisnici")
public abstract class Korisnik {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Integer id;

    @Column(unique = true, nullable = false)
    protected String username;

    @Column(nullable = false)

    protected String password;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean potrebnaPromjenaLozinke = false;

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

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Integer getID() {return id;}
    public void setUsername(String s) {this.username = s;}
    public void setPassword(String s) {this.password = s;}
    public boolean isPotrebnaPromjenaLozinke() {
        return potrebnaPromjenaLozinke;
    }

    public void setPotrebnaPromjenaLozinke(boolean potrebnaPromjenaLozinke) {
        this.potrebnaPromjenaLozinke = potrebnaPromjenaLozinke;
    }
}
