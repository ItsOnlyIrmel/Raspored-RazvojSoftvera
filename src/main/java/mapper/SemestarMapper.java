package mapper;

import dto.SemestarDTO;
import model.Semestar;

public class SemestarMapper {

    public static SemestarDTO toDTO(Semestar semestar) {
        if (semestar == null) return null;

        SemestarDTO dto = new SemestarDTO();
        dto.setId(semestar.getId());
        dto.setNaziv(semestar.getTip());
        dto.setAkademskaGodina(semestar.getAkademskaGodina());
        dto.setBroj(semestar.getBroj());
        return dto;
    }

    public static Semestar toEntity(SemestarDTO dto) {
        if (dto == null) return null;

        Semestar semestar = new Semestar();
        semestar.setId(dto.getId());
        semestar.setTip(dto.getNaziv());
        semestar.setAkademskaGodina(dto.getAkademskaGodina());
        semestar.setBroj(dto.getBroj());
        return semestar;
    }
}
