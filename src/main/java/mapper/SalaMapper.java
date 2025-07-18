package mapper;

import dto.SalaDTO;
import model.Sala;
import model.Zgrada;

public class SalaMapper {

    public static SalaDTO toDTO(Sala sala) {
        if (sala == null) return null;

        Integer zgradaId = sala.getZgrada() != null ? sala.getZgrada().getId() : null;
        String zgradaNaziv = sala.getZgrada() != null ? sala.getZgrada().getNaziv() : null;

        return new SalaDTO(
                sala.getId(),
                sala.getNaziv(),
                zgradaId,
                zgradaNaziv
        );
    }

    public static Sala toEntity(SalaDTO dto) {
        if (dto == null) return null;

        Sala sala = new Sala();
        sala.setId(dto.getId());
        sala.setNaziv(dto.getNaziv());

        if (dto.getZgradaId() != null) {
            Zgrada zgrada = new Zgrada();
            zgrada.setId(dto.getZgradaId());
            sala.setZgrada(zgrada);
        }

        return sala;
    }
}
