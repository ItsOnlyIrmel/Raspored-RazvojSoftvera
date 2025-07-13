package controller;

import dto.RezervacijaDTO;
import model.Rezervacija;
import service.NastavnikService;

import java.util.List;
public class RezervacijaController {
    private final NastavnikService service;

    public RezervacijaController(NastavnikService service) {
        this.service = service;
    }

    public boolean dodajRezervaciju(RezervacijaDTO dto) {
        return service.dodajRezervaciju(dto);
    }

    public boolean izmijeniRezervaciju(RezervacijaDTO dto){
        return service.izmijeniRezervaciju(dto);
    }
    public List<Rezervacija> getSveRezervacije() {
        return service.getSveRezervacije();
    }

    public List<Rezervacija> getMojeRezervacije() {
        return service.getMojeRezervacije();
    }

    public void obrisiRezervaciju(int id) {
        service.obrisiRezervaciju(id);
    }


}
