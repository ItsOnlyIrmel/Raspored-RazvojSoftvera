package controller;


import dto.GrupaDTO;
import mapper.GrupaMapper;
import model.*;
import service.ProdekanService;
import java.util.List;

public class GrupaController {
    private final ProdekanService service;

    public GrupaController(ProdekanService service){this.service = service;}

    public void dodajGrupu(GrupaDTO dto){
        service.dodajGrupu(dto.getOznaka(), dto.getTip(), dto.getSemestar().getId(), dto.getNastavnik().getId(), dto.getPredmet().getId(), dto.getBrojStudenata());
    }

    public void izmijeniGrupu(GrupaDTO grupa){
        service.izmijeniGrupu(grupa);
    }

    public void obrisiGrupu(Integer grupaId){
        service.obrisiGrupu(grupaId);
    }

    public List<Grupa> getGrupeZaSemestar(Integer semestarId) {
        return service.getGrupeZaSemestar(semestarId);
    }

    public List<Semestar> getSviSemestri() {return service.getSviSemestri();}

    public List<Predmet> getAllPredmeti() {return service.getAllPredmeti();}

    public List<Nastavnik> getSviNastavnici(){return service.getSviNastavnici();}

    public List<Grupa> getSveGrupe(){return service.getSveGrupe();}

}
