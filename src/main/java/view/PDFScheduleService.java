package view;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import model.Raspored;
import model.Rezervacija;
import model.TipGrupe;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.HashMap;

public class PDFScheduleService {

    private static final float MARGIN = 36;
    private static final float HEADER_HEIGHT = 30;
    private static final float TIME_COLUMN_WIDTH = 60;
    private static final LocalTime SCHEDULE_START_TIME = LocalTime.of(8, 0);
    private static final LocalTime SCHEDULE_END_TIME = LocalTime.of(20, 0);
    private static final long TOTAL_MINUTES = ChronoUnit.MINUTES.between(SCHEDULE_START_TIME, SCHEDULE_END_TIME);

    public void generisiPdfRasporeda(List<Object> termini, LocalDate pocetakSedmice, String naslov, File file) throws Exception {
        Rectangle pageSize = PageSize.A4.rotate();
        Document document = new Document(pageSize);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        PdfContentByte canvas = writer.getDirectContent();

        drawTitle(document, naslov);

        float scheduleAreaWidth = pageSize.getWidth() - (2 * MARGIN) - TIME_COLUMN_WIDTH;
        float scheduleAreaHeight = pageSize.getHeight() - (2 * MARGIN) - HEADER_HEIGHT - 50;
        float scheduleStartY = pageSize.getHeight() - MARGIN - HEADER_HEIGHT - 40;
        float scheduleStartX = MARGIN + TIME_COLUMN_WIDTH;

        drawScheduleGridAndHeaders(writer, scheduleStartX, scheduleStartY, scheduleAreaWidth, scheduleAreaHeight, pocetakSedmice);

        Map<Integer, List<Object>> danToTermini = groupTerminiByDay(termini);

        float dayColumnWidth = scheduleAreaWidth / 6;
        for (int danIdx = 0; danIdx < 6; danIdx++) {
            List<Object> terminiDana = danToTermini.get(danIdx);
            terminiDana.sort(Comparator.comparing(this::getStartTime));

            List<List<Object>> kolone = calculateColumns(terminiDana);

            int totalKolona = kolone.size();
            for (int colIdx = 0; colIdx < totalKolona; colIdx++) {
                for (Object terminObj : kolone.get(colIdx)) {
                    long startMin = ChronoUnit.MINUTES.between(SCHEDULE_START_TIME, getStartTime(terminObj));
                    long durMin = ChronoUnit.MINUTES.between(getStartTime(terminObj), getEndTime(terminObj));

                    float eventWidth = dayColumnWidth / totalKolona;
                    float eventHeight = (float) (durMin * (scheduleAreaHeight / TOTAL_MINUTES));
                    float eventX = scheduleStartX + (danIdx * dayColumnWidth) + (colIdx * eventWidth);
                    float eventY = scheduleStartY - (float) (startMin * (scheduleAreaHeight / TOTAL_MINUTES)) - eventHeight;

                    drawEventBox(canvas, terminObj, eventX, eventY, eventWidth, eventHeight);
                }
            }
        }

        document.close();
    }

    private void drawTitle(Document document, String naslov) throws DocumentException {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.BLACK);
        Paragraph title = new Paragraph(naslov, titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(30);
        document.add(title);
    }

    private void drawScheduleGridAndHeaders(PdfWriter writer, float startX, float startY, float width, float height, LocalDate pocetakSedmice) throws DocumentException {
        PdfContentByte canvas = writer.getDirectContent();
        canvas.saveState();
        canvas.setLineWidth(0.5f);
        canvas.setColorStroke(Color.LIGHT_GRAY);

        float dayWidth = width / 6;
        for (int i = 0; i <= 6; i++) {
            canvas.moveTo(startX + (i * dayWidth), startY);
            canvas.lineTo(startX + (i * dayWidth), startY - height);
        }
        int totalHours = (int) ChronoUnit.HOURS.between(SCHEDULE_START_TIME, SCHEDULE_END_TIME);
        float hourHeight = height / totalHours;
        for (int i = 0; i <= totalHours; i++) {
            canvas.moveTo(startX, startY - (i * hourHeight));
            canvas.lineTo(startX + width, startY - (i * hourHeight));
        }
        canvas.stroke();
        canvas.restoreState();

        Color headerBgColor = new Color(230, 230, 230);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

        PdfPTable dayTable = new PdfPTable(6);
        dayTable.setTotalWidth(width);
        String[] dani = { "PONEDJELJAK", "UTORAK", "SRIJEDA", "ČETVRTAK", "PETAK", "SUBOTA" };
        for (int i = 0; i < dani.length; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(dani[i], headerFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(headerBgColor);
            cell.setPadding(5);
            dayTable.addCell(cell);
        }
        dayTable.writeSelectedRows(0, -1, startX, startY + HEADER_HEIGHT, writer.getDirectContent());

        PdfPTable timeTable = new PdfPTable(1);
        timeTable.setTotalWidth(TIME_COLUMN_WIDTH);
        for(int i = 0; i < totalHours; i++) {
            String timeText = SCHEDULE_START_TIME.plusHours(i) + " - " + SCHEDULE_START_TIME.plusHours(i+1);
            PdfPCell cell = new PdfPCell(new Phrase(timeText, headerFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBackgroundColor(headerBgColor);
            cell.setFixedHeight(hourHeight);
            timeTable.addCell(cell);
        }
        timeTable.writeSelectedRows(0, -1, MARGIN, startY, writer.getDirectContent());
    }

    public void generisiPdfSaSlike(JPanel panelZaSlikanje, String naslov, File file) throws Exception {
        // 1. Kreiramo sliku u memoriji (BufferedImage)
        int width = panelZaSlikanje.getWidth();
        int height = panelZaSlikanje.getHeight();
        BufferedImage slika = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = slika.createGraphics();
        panelZaSlikanje.paint(g2d);
        g2d.dispose();

        // 2. Kreiramo PDF dokument sa STANDARDNOM, A4 horizontalnom veličinom
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // 3. Dodajemo naslov
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Paragraph title = new Paragraph(naslov, titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // 4. Konvertujemo BufferedImage u iText Image
        Image pdfSlika = Image.getInstance(slika, null);

        // --- IZMJENA POČINJE OVDJE ---

        // 5. Izračunavamo dostupan prostor na stranici
        float printableWidth = document.getPageSize().getWidth() - document.leftMargin() - document.rightMargin();
        float printableHeight = document.getPageSize().getHeight() - document.topMargin() - document.bottomMargin() - 50;

        // 6. KORAK 1: Skaliramo sliku da proporcionalno stane u prostor.
        // Ovo nam daje ispravnu, proporcionalnu širinu i početnu visinu.
        pdfSlika.scaleToFit(printableWidth, printableHeight);

        // 7. KORAK 2: Sada uzimamo izračunatu visinu i blago je povećavamo.
        float finalWidth = pdfSlika.getScaledWidth();
        float finalHeight = pdfSlika.getScaledHeight() * 1.40f; // Povećaj visinu za 20%

        // Sigurnosna provjera da nova, razvučena visina ne pređe visinu stranice
        if (finalHeight > printableHeight) {
            finalHeight = printableHeight;
        }

        // 8. Primjenjujemo konačne dimenzije (proporcionalna širina, blago razvučena visina)
        pdfSlika.scaleAbsolute(finalWidth, finalHeight);

        // --- IZMJENA ZAVRŠAVA OVDJE ---

        pdfSlika.setAlignment(Element.ALIGN_CENTER);
        document.add(pdfSlika);
        drawLegend(document);
        // 9. Zatvaramo dokument
        document.close();
    }
    private void drawEventBox(PdfContentByte canvas, Object terminObj, float x, float y, float width, float height) throws DocumentException {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
        Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
        Font timeFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 7, Color.DARK_GRAY);

        String naslov, red2, red3, red4;
        Color background;

        if (terminObj instanceof Rezervacija) {
            Rezervacija rez = (Rezervacija) terminObj;
            naslov = rez.getSvrha();
            red2 = rez.getNastavnik().toString();
            red3 = rez.getSala().getNaziv();
            red4 = getStartTime(rez) + " - " + getEndTime(rez);
            background = new Color(255, 140, 0);
        } else {
            Raspored termin = (Raspored) terminObj;
            naslov = termin.getPredmet().getNaziv();
            red2 = termin.getNastavnik().toString();
            red3 = termin.getGrupa().getOznaka() + " / " + termin.getSala().getNaziv();
            red4 = getStartTime(termin) + " - " + getEndTime(termin);

            if (termin.getGrupa().getTip() == TipGrupe.PREDAVANJA) background = new Color(255, 125, 125);
            else if(termin.getGrupa().getTip() == TipGrupe.AUDITORNE) background = new Color(120, 150, 255);
            else background = new Color(125, 255, 125);
        }

        // Crtanje pozadine ostaje isto
        canvas.saveState();
        canvas.setColorFill(background);
        canvas.setColorStroke(Color.DARK_GRAY);
        canvas.setLineWidth(0.5f);
        canvas.rectangle(x + 1, y + 1, width - 2, height - 2);
        canvas.fillStroke();
        canvas.restoreState();

        // --- KLJUČNA IZMJENA: DINAMIČKO KREIRANJE TEKSTA ---
        Paragraph p = new Paragraph();
        p.setLeading(10f); // Razmak između redova

        // Na osnovu visine, odlučujemo koliko redova teksta dodajemo
        p.add(new Chunk(naslov, titleFont));

        if (height > 35) { // Dovoljno mjesta za 2 reda
            p.add(new Chunk("\n" + red2, regularFont));
        }
        if (height > 50) { // Dovoljno mjesta za 3 reda
            p.add(new Chunk("\n" + red3, regularFont));
        }
        if (height > 65) { // Dovoljno mjesta za sva 4 reda
            p.add(new Chunk("\n" + red4, timeFont));
        }

        p.setAlignment(Element.ALIGN_CENTER);

        // Logika za ispis i vertikalno centriranje
        ColumnText ct = new ColumnText(canvas);
        ct.setSimpleColumn(x + 2, y, x + width - 2, y + height);
        ct.addElement(p);

        ct.setYLine(y + height);
        ct.go(true);
        float yPos = y + (height - (ct.getYLine() - y)) / 2;

        ct.setSimpleColumn(x + 2, y, x + width - 2, y + height);
        ct.setYLine(yPos);
        ct.addElement(p);
        ct.go();
    }

    private Map<Integer, List<Object>> groupTerminiByDay(List<Object> termini) {
        Map<Integer, List<Object>> map = new HashMap<>();
        for (int i = 0; i < 6; i++) map.put(i, new ArrayList<>());
        for (Object r : termini) {
            LocalDate datum = (r instanceof Raspored) ? ((Raspored) r).getDatum() : ((Rezervacija) r).getDatum();
            int idx = datum.getDayOfWeek().getValue() - 1;
            if (idx >= 0 && idx < 6) map.get(idx).add(r);
        }
        return map;
    }

    private List<List<Object>> calculateColumns(List<Object> terminiDana) {
        List<List<Object>> kolone = new ArrayList<>();
        if (terminiDana == null || terminiDana.isEmpty()) {
            return kolone;
        }
        for (Object novi : terminiDana) {
            boolean smjesten = false;
            for (List<Object> kolona : kolone) {
                Object zadnjiUKoloni = kolona.get(kolona.size() - 1);
                if (!getStartTime(novi).isBefore(getEndTime(zadnjiUKoloni))) {
                    kolona.add(novi);
                    smjesten = true;
                    break;
                }
            }
            if (!smjesten) {
                List<Object> novaKolona = new ArrayList<>();
                novaKolona.add(novi);
                kolone.add(novaKolona);
            }
        }
        return kolone;
    }

    private void drawLegend(Document document) throws DocumentException {
        // Definišemo boje i nazive za legendu
        Color bojaPredavanja = new Color(255, 125, 125);
        Color bojaAuditorne = new Color(120, 150, 255);
        Color bojaLab = new Color(125, 255, 125);
        Color bojaRezervacije = new Color(255, 140, 0);

        // Kreiramo tabelu za legendu
        PdfPTable legendTable = new PdfPTable(8); // 4 para (boja + tekst)
        legendTable.setWidthPercentage(80);
        legendTable.setSpacingBefore(20f); // Razmak između rasporeda i legende
        legendTable.getDefaultCell().setBorder(Rectangle.NO_BORDER);
        legendTable.setWidths(new float[]{1, 4, 1, 4, 1, 4, 1, 4}); // Odnos širina kolona

        Font legendFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        // Dodajemo Predavanja
        PdfPCell colorCellP = new PdfPCell();
        colorCellP.setBackgroundColor(bojaPredavanja);
        colorCellP.setBorder(Rectangle.BOX);
        legendTable.addCell(colorCellP);
        legendTable.addCell(new Phrase("Predavanja", legendFont));

        // Dodajemo Auditorne vježbe
        PdfPCell colorCellA = new PdfPCell();
        colorCellA.setBackgroundColor(bojaAuditorne);
        colorCellA.setBorder(Rectangle.BOX);
        legendTable.addCell(colorCellA);
        legendTable.addCell(new Phrase("Auditorne vježbe", legendFont));

        // Dodajemo Laboratorijske vježbe
        PdfPCell colorCellL = new PdfPCell();
        colorCellL.setBackgroundColor(bojaLab);
        colorCellL.setBorder(Rectangle.BOX);
        legendTable.addCell(colorCellL);
        legendTable.addCell(new Phrase("Laboratorijske vježbe", legendFont));

        // Dodajemo Rezervacije
        PdfPCell colorCellR = new PdfPCell();
        colorCellR.setBackgroundColor(bojaRezervacije);
        colorCellR.setBorder(Rectangle.BOX);
        legendTable.addCell(colorCellR);
        legendTable.addCell(new Phrase("Rezervacije", legendFont));

        document.add(legendTable);
    }

    private LocalTime getStartTime(Object termin) {
        return (termin instanceof Raspored) ? ((Raspored) termin).getVrijemePocetka() : ((Rezervacija) termin).getVrijemePocetka();
    }

    private LocalTime getEndTime(Object termin) {
        return (termin instanceof Raspored) ? ((Raspored) termin).getVrijemeKraja() : ((Rezervacija) termin).getVrijemeKraja();
    }
}