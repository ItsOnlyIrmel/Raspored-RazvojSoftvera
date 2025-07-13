package controller;

import dto.SemestarDTO;
import mapper.SemestarMapper;
import model.Semestar;
import service.ProdekanService;

import java.util.List;
import java.util.stream.Collectors;

public class SemestarController {

    private final ProdekanService service;

    public SemestarController(ProdekanService service) {
        this.service = service;
    }

    public void dodajSemestar(SemestarDTO dto) {
        service.dodajSemestar(SemestarMapper.toEntity(dto));
    }

    public void izmijeniSemestar(SemestarDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("ID semestra ne može biti null za ažuriranje");
        }
        Semestar entity = SemestarMapper.toEntity(dto);
        service.izmijeniSemestar(entity);
    }

    public void obrisiSemestar(Integer id) {
        service.obrisiSemestar(id);
    }

//    public List<SemestarDTO> dohvatiSveSemestre() {
//        List<Semestar> semesters = service.getAllSemesters();
//        return semesters.stream().map(SemestarMapper::toDTO).collect(Collectors.toList());
//    }
//
//    public SemestarDTO dohvatiSemestarPoId(Integer id) {
//        Semestar semestar = service.getById(id);
//        return SemestarMapper.toDTO(semestar);
//    }
}
