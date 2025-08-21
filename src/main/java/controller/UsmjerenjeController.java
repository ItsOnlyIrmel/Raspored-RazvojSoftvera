package controller;

import dto.UsmjerenjeDTO;
import mapper.UsmjerenjeMapper;
import service.ProdekanService;

import java.util.List;

public class UsmjerenjeController {
    private final ProdekanService service;

    public UsmjerenjeController() {
        this.service = new ProdekanService();
    }

    public void dodaj(UsmjerenjeDTO dto) {
        service.dodajUsmjerenje(dto.getNaziv());
    }

    public void izmijeni(String stariNaziv, String noviNaziv){
        service.izmijeniUsmjerenje(stariNaziv, noviNaziv);
    }

    public void obrisi(String naziv){
        service.izbrisiUsmjerenje(naziv);
    }
}
