package controller;

import dto.SalaDTO;
import service.ProdekanService;

public class SalaController {
    private ProdekanService service;

    public SalaController(ProdekanService service){this.service = service;}

    public void dodajZgraduISalu(String nazivZgrade, String nazivSale){
        service.dodajZgraduISalu(nazivZgrade, nazivSale);
    }

    public void izbrisiSalu(SalaDTO dto){
        service.izbrisiSalu(dto.getNaziv());
    }

    public void izmijeniSalu(String stariNaziv, String noviNaziv){
        service.izmijeniSalu(stariNaziv, noviNaziv);
    }
}
