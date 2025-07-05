package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("student")
@Table(name = "studenti")
public class Student extends Korisnik {
    private String indeks;
    public Student() {
        super();
    }

    public Student(Integer id, String username, String password,String indeks) {
        super(id, username, password);
        this.indeks=indeks;
    }
    public String getIndeks() { return indeks; }
    public void setIndeks(String indeks) { this.indeks = indeks; }

    @Override
    public String getUloga() {
        return "student";
    }
}
