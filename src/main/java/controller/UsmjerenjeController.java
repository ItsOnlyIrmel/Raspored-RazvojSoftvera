package controller;

import dto.UsmjerenjeDTO;
import mapper.UsmjerenjeMapper;
import model.Usmjerenje;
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

    public void izmijeni(Integer usmjerenjeId, String noviNaziv){
        service.izmijeniUsmjerenje(usmjerenjeId, noviNaziv);
    }

    public void obrisi(String naziv){
        service.izbrisiUsmjerenje(naziv);
    }

    public List<UsmjerenjeDTO> getAll() {return service.getSvaUsmjerenja().stream().map(UsmjerenjeMapper::toDTO).toList();}
}
