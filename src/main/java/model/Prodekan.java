package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("prodekan")
public class Prodekan extends Korisnik {

    public Prodekan() {
        super();
    }

    public Prodekan(Integer id, String username, String password) {
        super(id, username, password);
    }

    @Override
    public String getUloga() {
        return "prodekan";
    }
    public String getUsername(){
        return username;
    }
}
//id nasljedjujemo iz korisnik zato ovdje nema