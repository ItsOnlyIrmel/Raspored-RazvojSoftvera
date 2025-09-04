package controller;


import dto.NastavnikDTO;
import service.ProdekanService;


public class NastavnikController {
    private final ProdekanService nastavnikService;

    public NastavnikController(ProdekanService nastavnikService) {
        this.nastavnikService = nastavnikService;
    }

    public void dodajNastavnika(NastavnikDTO dto) {
        nastavnikService.dodajNastavnika(dto);
    }

    public void azurirajNastavnika(NastavnikDTO dto) {
        nastavnikService.azurirajNastavnika(dto);
    }
}
