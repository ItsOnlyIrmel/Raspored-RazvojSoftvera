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
        service.izbrisiZgradu(dto.getId());
    }

    public void izmijeniZgradu(Integer zgradaId, String noviNaziv){
        try {
        service.izmijeniZgradu(zgradaId, noviNaziv);
        }catch (IllegalArgumentException e) {
            throw e;
        }
    }

    public void izbrisiZgraduPoNazivu(String naziv){service.izbrisiZgraduPoNazivu(naziv);}
}
