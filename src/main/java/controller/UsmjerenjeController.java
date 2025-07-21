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

//    public List<UsmjerenjeDTO> getSvi() {
//        return service.getSvi().stream().map(UsmjerenjeMapper::toDTO).toList();
//    }
//
//    public UsmjerenjeDTO getByNaziv(String naziv) {
//        return UsmjerenjeMapper.toDTO(service.getByNaziv(naziv));
//    }
}
