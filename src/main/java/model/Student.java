package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("student")
public class Student extends Korisnik {

    public Student() {
        super();
    }

    public Student(Integer id, String username, String password) {
        super(id, username, password);
    }

    @Override
    public String getUloga() {
        return "student";
    }
}
