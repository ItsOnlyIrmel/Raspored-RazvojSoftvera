package controller;

import dto.PredmetDTO;
import mapper.PredmetMapper;
import model.Predmet;
import model.Usmjerenje;
import service.ProdekanService;

import java.util.List;
import java.util.stream.Collectors;

public class PredmetController {
    private final ProdekanService service;

    public PredmetController(ProdekanService service) {
        this.service = service;
    }
    /*
    public void dodajPredmet(PredmetDTO dto, String usmjerenjeNaziv) {
        service.dodajPredmet(dto,usmjerenjeNaziv);
    }
    */
    public void updatePredmet(PredmetDTO dto) {
        service.izmijeniPredmet(dto.getNaziv(), dto.getSemestar(), dto.getNaziv(), dto.getSemestar());
    }

    public void obrisiPredmet(String naziv, int semestar) {
        service.izbrisiPredmet(naziv, semestar);
    }

    public List<PredmetDTO> getSviPredmeti() {
        return service.getAllPredmeti().stream()
                .map(PredmetMapper::toDTO)
                .collect(Collectors.toList());
    }
/*
    public List<PredmetDTO> filtrirajPoUsmjerenju(String nazivUsmjerenja) {
        return service.filtrirajPredmetePoUsmjerenju(nazivUsmjerenja).stream()
                .map(PredmetMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<PredmetDTO> filtrirajPoSemestru(int semestar) {
        return service.filtrirajPredmetePoSemestru(semestar).stream()
                .map(PredmetMapper::toDTO)
                .collect(Collectors.toList());
    }

 */
}
