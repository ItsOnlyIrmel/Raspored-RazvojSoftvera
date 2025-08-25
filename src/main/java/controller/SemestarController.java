package controller;

import dto.SemestarDTO;
import mapper.SemestarMapper;
import model.Semestar;
import service.ProdekanService;

import java.util.List;
import java.util.stream.Collectors;

public class SemestarController {

    private final ProdekanService service;

    public SemestarController() {
        this.service = new ProdekanService();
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

    public List<Semestar> getSviSemestri() {return service.getSviSemestri();}
}
