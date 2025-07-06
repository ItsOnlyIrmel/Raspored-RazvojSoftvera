package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("prodekan")
@Table(name = "prodekani")
public class Prodekan extends Korisnik {

    public Prodekan() {
        super();
        //setUloga(getUloga());
    }

    public Prodekan(String username, String password) {
        super(username, password);
        //setUloga(getUloga());
    }


    @Override
    public String getUloga() {
        return "prodekan";
    }


}
//id nasljedjujemo iz korisnik zato ovdje nema