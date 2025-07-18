package mapper;

import dto.NastavnikDTO;
import model.Nastavnik;

public class NastavnikMapper {

    public static NastavnikDTO toDTO(Nastavnik nastavnik) {
        if (nastavnik == null) return null;

        NastavnikDTO dto = new NastavnikDTO();
        dto.setId(nastavnik.getId());
        dto.setUsername(nastavnik.getUsername());
        dto.setZvanje(nastavnik.getZvanje());
        dto.setOdsjek(nastavnik.getOdsjek());
        return dto;
    }

    public static Nastavnik toEntity(NastavnikDTO dto) {
        if (dto == null) return null;

        Nastavnik nastavnik = new Nastavnik();
        nastavnik.setUsername(dto.getUsername());
        nastavnik.setZvanje(dto.getZvanje());
        nastavnik.setOdsjek(dto.getOdsjek());
        return nastavnik;
    }

    public static void updateEntityFromDTO(NastavnikDTO dto, Nastavnik entity) {
        if (dto == null || entity == null) return;
        entity.setUsername(dto.getUsername());
        entity.setZvanje(dto.getZvanje());
        entity.setOdsjek(dto.getOdsjek());
    }
}
