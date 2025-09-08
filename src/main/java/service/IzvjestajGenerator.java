package service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import model.Raspored;
import model.Rezervacija;
import model.TipGrupe;

import java.io.FileOutputStream;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class IzvjestajGenerator {
    public static void generisiIzvjestajPDF(List<Raspored> rasporedi, List<Rezervacija> rezervacije, String putanja, String mjesec, int godina) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, new FileOutputStream(putanja));
        doc.open();

        Font naslovFont = new Font(Font.HELVETICA, 14, Font.BOLD);
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        Font cellFont = new Font(Font.HELVETICA, 10);
        Font totalFont = new Font(Font.HELVETICA, 10, Font.BOLDITALIC);

        Paragraph naslov = new Paragraph("IZVJEŠTAJ O ODRŽANOJ NASTAVI I VANREDNIM AKTIVNOSTIMA", naslovFont);
        naslov.setAlignment(Element.ALIGN_CENTER);
        doc.add(naslov);

        Paragraph podnaslov = new Paragraph(String.format("za mjesec %s, %d. godine\n\n", mjesec, godina), cellFont);
        podnaslov.setAlignment(Element.ALIGN_CENTER);
        doc.add(podnaslov);

        PdfPTable tabela = new PdfPTable(6);
        tabela.setWidthPercentage(100);
        tabela.setWidths(new float[]{20, 10, 30, 20, 10, 10});

        tabela.addCell(new PdfPCell(new Phrase("Nastavni predmet / Svrha", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Datum", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Mjesto i vrijeme", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Grupa studenata", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Sati P", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Sati V/L", headerFont)));

        long ukupnoSatiPredavanja = 0;
        long ukupnoSatiVjezbi = 0;

        for (Raspored r : rasporedi) {
            long trajanjeMin = ChronoUnit.MINUTES.between(r.getVrijemePocetka(), r.getVrijemeKraja());
            double sati = (double)trajanjeMin / 60; // Zaokruživanje na veći broj sati

            tabela.addCell(new PdfPCell(new Phrase(r.getPredmet().getNaziv(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(r.getDatum().toString(), cellFont))); // Koristimo tačan datum
            tabela.addCell(new PdfPCell(new Phrase(r.getSala().getNaziv() + " (" + r.getVrijemePocetka() + "-" + r.getVrijemeKraja() + ")", cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(r.getGrupa() != null ? r.getGrupa().getOznaka() : "", cellFont)));

            if (r.getTipCasa() == TipGrupe.PREDAVANJA) {
                tabela.addCell(new PdfPCell(new Phrase(String.format("%.1f", sati), cellFont))); // Formatira na jednu decimalu
                tabela.addCell(new PdfPCell(new Phrase("0", cellFont)));
                ukupnoSatiPredavanja += sati; // Ovdje se nakupljaju decimalni sati

            } else {
                tabela.addCell(new PdfPCell(new Phrase("0", cellFont)));
                tabela.addCell(new PdfPCell(new Phrase(String.format("%.1f", sati), cellFont)));
                ukupnoSatiVjezbi += sati; // Ovdje se nakupljaju decimalni sati
            }
        }

        for (Rezervacija rez : rezervacije) {
            long trajanjeMin = ChronoUnit.MINUTES.between(rez.getVrijemePocetka(), rez.getVrijemeKraja());
            double sati = (double) trajanjeMin / 60;

            tabela.addCell(new PdfPCell(new Phrase(rez.getSvrha(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(rez.getDatum().toString(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(rez.getSala().getNaziv() + " (" + rez.getVrijemePocetka() + "-" + rez.getVrijemeKraja() + ")", cellFont)));
            tabela.addCell(new PdfPCell(new Phrase("Rezervacija", cellFont))); // Nema grupe

            tabela.addCell(new PdfPCell(new Phrase("0", cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(String.format("%.1f", sati), cellFont)));
            ukupnoSatiVjezbi += sati; // Ovdje se nakupljaju decimalni sati
        }

        PdfPCell prazno = new PdfPCell(new Phrase("UKUPNO:", totalFont));
        prazno.setColspan(4);
        prazno.setBorder(Rectangle.NO_BORDER);
        prazno.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabela.addCell(prazno);
        tabela.addCell(new PdfPCell(new Phrase(String.valueOf(ukupnoSatiPredavanja), totalFont)));
        tabela.addCell(new PdfPCell(new Phrase(String.valueOf(ukupnoSatiVjezbi), totalFont)));

        doc.add(tabela);


        doc.add(new Paragraph("\n\n* Spiskovi studenata nalaze se kod predmetnog nastavnika/saradnika.", cellFont));
        doc.add(new Paragraph("\n\n\nIzvršilac: ____________________________________      Prodekan za nastavu: ___________________________\n\nDekan: _______________________\n\nDatum podnošenja izvještaja: ____________________", cellFont));

        doc.close();
    }
}