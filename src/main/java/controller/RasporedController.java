package controller;

import dto.RasporedDTO;
import mapper.RasporedMapper;
import model.TipGrupe;
import service.ProdekanService;
import service.StudentService;

import java.util.List;
import java.util.stream.Collectors;

public class RasporedController {
    private ProdekanService prodekanService;
    private StudentService studentService;

    public RasporedController(ProdekanService service) {
        this.prodekanService = service;
        this.studentService = new StudentService();
    }

    public RasporedController(StudentService service) {
        this.studentService = service;
        this.prodekanService = new ProdekanService();
    }
    public void dodajTerminURaspored(RasporedDTO dto) {
        prodekanService.dodajTerminURaspored(dto.getPredmetId(), dto.getSalaId(), dto.getGrupaId(), dto.getNastavnikId(), dto.getDan(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), dto.getTipCasa());
    }

//    public List<RasporedDTO> filtrirajPoNastavniku(String ime) {
//        return service.filtrirajPoNastavniku(ime).stream()
//                .map(RasporedMapper::toDTO)
//                .collect(Collectors.toList());
//    }
//
//    public List<RasporedDTO> filtrirajPoPredmetu(String naziv) {
//        return service.filtrirajPoPredmetu(naziv).stream()
//                .map(RasporedMapper::toDTO)
//                .collect(Collectors.toList());
//    }
//
//    public List<RasporedDTO> filtrirajPoUsmjerenju(String naziv) {
//        return service.filtrirajPoUsmjerenju(naziv).stream()
//                .map(RasporedMapper::toDTO)
//                .collect(Collectors.toList());
//    }
//
//    public List<RasporedDTO> filtrirajPoSali(String naziv) {
//        return service.filtrirajPoSali(naziv).stream()
//                .map(RasporedMapper::toDTO)
//                .collect(Collectors.toList());
//    }

    public List<RasporedDTO> filtrirajPoKombinaciji(
            List<Integer> predmetIds,
            List<Integer> nastavnikIds,
            List<Integer> grupaIds,
            List<Integer> semestarIds,
            List<TipGrupe> tipoviCasa,
            List<Integer> godineIds,
            List<Integer> usmjerenjeIds,
            List<Integer> zgradaIds,
            List<Integer> salaIds
    ) {
        // Implementacija u service sloju - vraća listu DTO filtriranu po svim parametrima
        return prodekanService.filtrirajPoKombinaciji(predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa, godineIds, usmjerenjeIds, zgradaIds, salaIds);
    }
};
