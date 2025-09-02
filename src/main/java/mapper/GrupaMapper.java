package mapper;

import dto.GrupaDTO;
import model.Grupa;

public class GrupaMapper {

    public static GrupaDTO toDTO(Grupa g) {
        GrupaDTO dto = new GrupaDTO();
        dto.setId(g.getId());
        dto.setOznaka(g.getOznaka());
        dto.setTip(g.getTip());
        dto.setSemestar(g.getSemestar());
        dto.setBrojStudenata(g.getBrojStudenata());
        return dto;
    }

    public static Grupa fromDTO(GrupaDTO dto) {
        Grupa g = new Grupa();
        g.setOznaka(dto.getOznaka());
        g.setTip(dto.getTip());
        g.setSemestar(dto.getSemestar());
        g.setBrojStudenata(dto.getBrojStudenata());
        return g;
    }
}
