package controller;

import dto.ZgradaDTO;
import service.ProdekanService;

public class ZgradaController {
    private ProdekanService service;

    public ZgradaController(ProdekanService service){this.service = service;}

    public void dodajZgradu(ZgradaDTO dto){
        service.dodajZgradu(dto.getNaziv());
    }

    public void izbrisiZgradu(ZgradaDTO dto){
        service.izbrisiZgradu(dto.getNaziv());
    }

    public void izmijeniZgradu(String stariNaziv, String noviNaziv){
        service.izmijeniZgradu(stariNaziv, noviNaziv);
    }

    public void izbrisiZgraduPoNazivu(String naziv){service.izbrisiZgraduPoNazivu(naziv);}
}
