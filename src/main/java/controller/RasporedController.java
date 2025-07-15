package controller;

import dto.RasporedDTO;
import service.ProdekanService;

public class RasporedController{
    private ProdekanService service;

    public RasporedController(ProdekanService service){this.service = service;}

    public void dodajTerminURaspored(RasporedDTO dto){
        service.dodajTerminURaspored(dto.getPredmetId(), dto.getSalaId(), dto.getGrupaId(), dto.getNastavnikId(), dto.getDan(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), dto.getTipCasa());
    }
}