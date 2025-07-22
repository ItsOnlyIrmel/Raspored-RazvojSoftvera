package controller;


import dao.PredmetDAO;
import dto.GrupaDTO;
import dto.UsmjerenjeDTO;
import jakarta.persistence.EntityManager;
import mapper.GrupaMapper;
import model.*;
import service.ProdekanService;
import util.JPAUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GrupaController {
    private final ProdekanService service;

    public GrupaController(ProdekanService service){this.service = service;}

    public void dodajGrupu(GrupaDTO dto){
        service.dodajGrupu(dto.getOznaka(), dto.getTip(), dto.getSemestar().getId());
    }

    public void izmijeniGrupu(Grupa grupa){
        service.izmijeniGrupu(grupa);
    }

    public void obrisiGrupu(Integer grupaId){
        service.obrisiGrupu(grupaId);
    }

//    public List<Grupa> getGrupeZaPredmetISemestar(Integer predmetId, Integer semestarId) {
//        return service.getGrupeZaPredmetISemestar(predmetId, semestarId);
//    }

    public List<Grupa> getGrupeZaSemestar(Integer semestarId) {
        return service.getGrupeZaSemestar(semestarId);
    }

    public List<Semestar> getSviSemestri() {return service.getSviSemestri();}

    public List<Predmet> getAllPredmeti() {return service.getAllPredmeti();}

    public List<Nastavnik> getSviNastavnici(){return service.getSviNastavnici();}

    public List<Grupa> getSveGrupe(){return service.getSveGrupe();}

}
