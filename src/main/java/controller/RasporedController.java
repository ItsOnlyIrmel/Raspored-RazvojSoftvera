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
        prodekanService.dodajTerminURaspored(
                dto.getPredmetId(),
                dto.getSalaId(),
                dto.getGrupaId(),
                dto.getNastavnikId(),
                dto.getDan(),
                dto.getVrijemePocetka(),
                dto.getVrijemeKraja(),
                dto.getTipCasa(),
                dto.getDatum()
        );
    }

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
        return prodekanService.filtrirajPoKombinaciji(predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa, godineIds, usmjerenjeIds, zgradaIds, salaIds);
    }
}