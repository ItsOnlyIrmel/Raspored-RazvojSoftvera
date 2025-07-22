package org.example;

import dto.RasporedDTO;
import jakarta.persistence.EntityManager;
import model.Raspored;
import model.TipGrupe;
import service.ProdekanService;
import util.JPAUtil;

import java.util.ArrayList;
import java.util.List;

public class TestFiltriranja {
    public static void main(String[] args) {
        ProdekanService service = new ProdekanService();

        // Pretpostaviš da znaš ID predmeta "FP", npr. 1
        List<Integer> predmetIds = List.of(1);
        List<Integer> nastavnikIds = new ArrayList<>();
        List<Integer> grupaIds = new ArrayList<>();
        List<Integer> semestarIds = new ArrayList<>();
        List<TipGrupe> tipoviCasa = new ArrayList<>();

//        List<RasporedDTO> rezultat = service.filtrirajPoKombinaciji(
//                predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa
//        );

//        for (RasporedDTO dto : rezultat) {
//            System.out.println(dto.getId() + " | " +
//                    dto.getNazivPredmeta() + " | " +
//                    dto.getOznakaGrupe() + " | " +
//                    dto.getNazivSale() + " | " +
//                    dto.getDan() + " " + dto.getVrijemePocetka());
//        }

        EntityManager em = JPAUtil.getEntityManager();
        List<Raspored> lista = em.createQuery(
                "SELECT r FROM Raspored r JOIN FETCH r.grupa g JOIN FETCH r.sala WHERE g.predmet.id = 1",
                Raspored.class).getResultList();

        for (Raspored r : lista) {
            System.out.println("ID: " + r.getId()
                    + " | Predmet: " + r.getPredmet().getNaziv()
                    + " | Grupa: " + r.getGrupa().getOznaka()
                    + " | Sala: " + r.getSala().getNaziv());
        }

    }
}
