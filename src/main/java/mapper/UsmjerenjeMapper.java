package mapper;

import dto.UsmjerenjeDTO;
import model.Usmjerenje;

public class UsmjerenjeMapper {
    public static UsmjerenjeDTO toDTO(Usmjerenje u) {
        return new UsmjerenjeDTO(u.getId(), u.getNaziv());
    }

    public static Usmjerenje fromDTO(UsmjerenjeDTO dto) {
        Usmjerenje u = new Usmjerenje();
        u.setId(dto.getId());
        u.setNaziv(dto.getNaziv());
        return u;
    }
}
