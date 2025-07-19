package controller;

import dto.PredmetDTO;
//import dto.UsmjerenjeDTO;
import dto.UsmjerenjeDTO;
import mapper.PredmetMapper;
import model.Usmjerenje;
import service.ProdekanService;

import java.util.List;
import java.util.stream.Collectors;

public class PredmetController {
    private final ProdekanService service;

    public PredmetController(ProdekanService service) {
        this.service = service;
    }

    public void dodajPredmet(String naziv, int semestar, String usmjerenjeNaziv) {
        PredmetDTO dto = new PredmetDTO();
        dto.setNaziv(naziv);
        dto.setSemestar(semestar);
        service.dodajPredmet(dto, usmjerenjeNaziv);
    }

    public void izmijeniPredmet(String stariNaziv, int stariSemestar, String noviNaziv, int noviSemestar) {
        service.izmijeniPredmet(stariNaziv, stariSemestar, noviNaziv, noviSemestar);
    }

    public void izbrisiPredmet(String naziv, int semestar) {
        service.izbrisiPredmet(naziv, semestar);
    }

    public List<PredmetDTO> getAllPredmeti() {
        return service.getAllPredmeti().stream()
                .map(PredmetMapper::toDTO)
                .collect(Collectors.toList());
    }

//    public List<PredmetDTO> filtrirajPoUsmjerenju(String nazivUsmjerenja) {
//        return service.filtrirajPredmetePoUsmjerenju(nazivUsmjerenja).stream()
//                .map(PredmetMapper::toDTO)
//                .collect(Collectors.toList());
//    }
//
//    public List<PredmetDTO> filtrirajPoSemestru(int semestar) {
//        return service.filtrirajPredmetePoSemestru(semestar).stream()
//                .map(PredmetMapper::toDTO)
//                .collect(Collectors.toList());
//    }

    public List<UsmjerenjeDTO> getAllUsmjerenja() {
        return service.getAllUsmjerenja();
    }

    public List<UsmjerenjeDTO> getUsmjerenjaZaPredmet(int predmetId) {
        return service.getUsmjerenjaZaPredmet(predmetId);
    }

    public void poveziPredmetIUsmjerenje(int predmetId, int usmjerenjeId) {
        service.poveziPredmetIUsmjerenje(predmetId, usmjerenjeId);
    }

    public void ukloniPovezanostPredmetUsmjerenje(int predmetId, int usmjerenjeId) {
        service.ukloniPovezanostPredmetUsmjerenje(predmetId, usmjerenjeId);
    }



}
