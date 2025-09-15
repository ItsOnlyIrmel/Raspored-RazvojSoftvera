package controller;

import dto.PredmetDTO;
import dto.UsmjerenjeDTO;
import mapper.PredmetMapper;
import model.Nastavnik;
import model.Predmet;
import model.Semestar;
import service.ProdekanService;

import java.util.List;
import java.util.stream.Collectors;

public class PredmetController {
    private final ProdekanService service;

    public PredmetController(ProdekanService service) {
        this.service = service;
    }

    public void dodajPredmet(String naziv, Semestar semestar, String usmjerenjeNaziv) {
        PredmetDTO dto = new PredmetDTO();
        dto.setNaziv(naziv);
        dto.setSemestar(semestar);
        service.dodajPredmet(dto, usmjerenjeNaziv);
    }

    public void izmijeniPredmet(String stariNaziv, Semestar stariSemestar, String noviNaziv, Semestar noviSemestar) {
        service.izmijeniPredmet(stariNaziv, stariSemestar, noviNaziv, noviSemestar);
    }

    public void izbrisiPredmet(String naziv, Semestar semestar) {
        service.izbrisiPredmet(naziv, semestar);
    }

    public List<PredmetDTO> getAllPredmeti() {
        return service.getAllPredmeti().stream()
                .map(PredmetMapper::toDTO)
                .collect(Collectors.toList());
    }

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

    public List<Predmet> findPredmeti(Integer usmjerenjeId, Integer semestarId){
        return service.findPredmeti(usmjerenjeId, semestarId);
    }

    public PredmetDTO findPredmetById(Integer predmetId) {
        return service.findPredmetById(predmetId);
    }

    public Integer getPrimarnoUsmjerenjeId(Integer predmetId) {
        return service.getPrimarnoUsmjerenje(predmetId);
    }

    public List<Nastavnik> getNastavniciZaPredmet(Integer predmetId) {
        return service.getNastavniciZaPredmet(predmetId);
    }

    public List<Nastavnik> findNastavnici(Integer predmetId, String searchTerm) {
        return service.findNastavnici(predmetId, searchTerm);
    }

    public void dodajNastavnikaNaPredmet(Integer predmetId, Integer id) {
        service.dodajNastavnikaNaPredmet(predmetId, id);
    }

    public void ukloniNastavnikaSaPredmeta(Integer predmetId, Integer id) {
        service.ukloniNastavnikaSaPredmeta(predmetId, id);
    }
}
