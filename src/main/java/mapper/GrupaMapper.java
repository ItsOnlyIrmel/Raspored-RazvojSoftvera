package mapper;

import dto.GrupaDTO;
import model.Grupa;

public class GrupaMapper {

    // Mapiranje iz entiteta u DTO
    public static GrupaDTO toDTO(Grupa g) {
        GrupaDTO dto = new GrupaDTO();
        dto.setId(g.getId());
        dto.setOznaka(g.getOznaka());
        dto.setTip(g.getTip());
        //dto.setPredmet(g.getPredmet());
        dto.setSemestar(g.getSemestar());
        //dto.setNastavnik(g.getNastavnik());

        return dto;
    }

    // Mapiranje iz DTO u entitet -za bazu
    public static Grupa fromDTO(GrupaDTO dto) {
        Grupa g = new Grupa();
        g.setOznaka(dto.getOznaka());
        g.setTip(dto.getTip());
        //g.setPredmet(dto.getPredmet());
        g.setSemestar(dto.getSemestar());
        //g.setNastavnik(dto.getNastavnik());

        return g;
    }
}
