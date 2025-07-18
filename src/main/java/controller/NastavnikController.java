package controller;

import dto.NastavnikDTO;
import mapper.NastavnikMapper;
import model.Nastavnik;
import service.NastavnikService;
import service.ProdekanService;

import java.util.List;
import java.util.stream.Collectors;

public class NastavnikController {
    private final ProdekanService nastavnikService;

    public NastavnikController(ProdekanService nastavnikService) {
        this.nastavnikService = nastavnikService;
    }

//    public List<NastavnikDTO> getAllNastavnici() {
//        List<Nastavnik> entiteti = nastavnikService.getAllNastavnici();
//        return entiteti.stream()
//                .map(NastavnikMapper::toDTO)
//                .collect(Collectors.toList());
//    }
//
//    public NastavnikDTO getNastavnikById(Integer id) {
//        Nastavnik n = nastavnikService.getNastavnikById(id);
//        return NastavnikMapper.toDTO(n);
//    }
//
//    public NastavnikDTO saveNastavnik(NastavnikDTO dto) {
//        Nastavnik entity = NastavnikMapper.toEntity(dto);
//        Nastavnik saved = nastavnikService.saveNastavnik(entity);
//        return NastavnikMapper.toDTO(saved);
//    }
//
//    public NastavnikDTO updateNastavnik(NastavnikDTO dto) {
//        Nastavnik existing = nastavnikService.getNastavnikById(dto.getId());
//        if (existing == null) {
//            throw new RuntimeException("Nastavnik ne postoji");
//        }
//        NastavnikMapper.updateEntityFromDTO(dto, existing);
//        Nastavnik updated = nastavnikService.updateNastavnik(existing);
//        return NastavnikMapper.toDTO(updated);
//    }
//
//    public void deleteNastavnik(Integer id) {
//        nastavnikService.deleteNastavnik(id);
//    }
}
