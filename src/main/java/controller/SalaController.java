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
    public void izbrisiSalu(String nazivZgrade, String nazivSale) {
        if (nazivZgrade == null || nazivZgrade.isBlank() || nazivSale == null || nazivSale.isBlank()) {
            System.err.println("Naziv zgrade i sale ne mogu biti prazni.");
            return;
        }
        service.izbrisiSalu(nazivZgrade, nazivSale);
    }
    public void izmijeniSalu(String nazivZgrade, String stariNaziv, String noviNaziv) {
        try {
            service.izmijeniSalu(nazivZgrade, stariNaziv, noviNaziv);
        }catch (IllegalArgumentException e) {
            throw e;
        }
    }
    public void izbrisiSaluPoNazivu(String naziv){service.izbrisiSaluPoNazivu(naziv);}

}
