package controller;

import dto.RezervacijaDTO;
import model.Rezervacija;
import service.NastavnikService;

import java.util.List;
public class RezervacijaController {
    private final NastavnikService service;
    private final Integer nastavnikId;


    public RezervacijaController(NastavnikService service, Integer nastavnikId) {

        this.service = service;
        this.nastavnikId = nastavnikId;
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
        return service.getMojeRezervacije(this.nastavnikId);
    }

    public boolean obrisiRezervaciju(int id) {
        return service.obrisiRezervaciju(id);
    }


}
