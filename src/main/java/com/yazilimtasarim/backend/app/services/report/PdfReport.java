package com.yazilimtasarim.backend.app.services.report;

import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import java.awt.Color;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PdfReport implements Report {
    private static final Color INK = new Color(18,52,47);
    private static final Color GREEN = new Color(15,106,78);
    private static final Color LIGHT = new Color(235,244,239);
    private PDDocument document;
    private PDType0Font font;
    private PDPageContentStream canvas;
    private float y;

    @Override
    public byte[] write(ReportData data) throws IOException {
        try (var pdf = new PDDocument(); var out = new ByteArrayOutputStream();
             var stream = PdfReport.class.getResourceAsStream("/fonts/DejaVuSans.ttf")) {
            document = pdf;
            font = PDType0Font.load(pdf, stream);
            pdf.getDocumentInformation().setTitle(data.tournament().ad() + " | MatOps");
            try {
                page(data);
                table(data, "Puan sıralaması", ReportData.RANKING, new int[]{45,246,70,85,65}, data.rankingRows());
                table(data, "Maç sonuçları", ReportData.GAMES, new int[]{38,46,180,180,67}, data.gameRows());
            } finally {
                if (canvas != null) canvas.close();
            }
            pdf.save(out);
            return out.toByteArray();
        }
    }

    private void page(ReportData data) throws IOException {
        if (canvas != null) canvas.close();
        var sheet = new PDPage(PDRectangle.A4);
        document.addPage(sheet);
        canvas = new PDPageContentStream(document, sheet);
        var t = data.tournament();
        rect(42, 787, 511, 4, GREEN);
        text("MatOps    /    SATRANÇ TURNUVASI",42,764,10,GREEN);
        text("SONUÇ RAPORU",463,764,10,GREEN);
        y = 729;
        for (String line : wrap(t.ad(), 510, 19)) {
            text(line,42,y,19,INK);
            y -= 24;
        }
        String details = data.format()+"   •   "+data.standings().size()+" oyuncu   •   "+
                data.roundsPlayed()+"/"+t.turSayisi()+" tur   •   Tempo "+t.tempo();
        for (String line : wrap(details,510,10)) {
            text(line,42,y,10,INK);
            y -= 15;
        }
        rect(42,48,511,1,LIGHT);
        text("MatOps    /    Turnuva #"+t.id(),42,31,9,GREEN);
        text("Sayfa "+document.getNumberOfPages(),492,31,9,GREEN);
    }

    private void table(ReportData data, String title, List<String> labels, int[] widths,
                       List<List<String>> rows) throws IOException {
        boolean header = true;
        int n = 0;
        for (var row : rows) {
            var cells = new ArrayList<List<String>>();
            int lines = 1;
            for (int i=0; i<row.size(); i++) {
                var cell = wrap(row.get(i),widths[i]-14,10);
                cells.add(cell);
                lines = Math.max(lines,cell.size());
            }
            float height = 12 + 14 * lines;
            if (y - height - (header ? 58 : 0) < 62) {
                page(data);
                header = true;
            }
            if (header) {
                text(title,42,y-21,14,GREEN);
                y -= 33;
                rect(42,y-25,511,25,INK);
                int x = 49;
                for (int i=0; i<labels.size(); i++) {
                    text(labels.get(i),x,y-17,10,Color.WHITE);
                    x += widths[i];
                }
                y -= 25;
                header = false;
            }
            if (n++ % 2 == 0) rect(42,y-height,511,height,LIGHT);
            int x = 49;
            for (int i=0; i<cells.size(); i++) {
                float lineY = y-17;
                for (String line : cells.get(i)) {
                    text(line,x,lineY,10,INK);
                    lineY -= 14;
                }
                x += widths[i];
            }
            y -= height;
        }
    }

    private List<String> wrap(String raw, int width, int size) throws IOException {
        var lines = new ArrayList<String>();
        var line = new StringBuilder();
        float used = 0;
        for (int cp : raw.replaceAll("\\p{Cntrl}"," ").codePoints().toArray()) {
            String ch = Character.toString(cp);
            float w;
            try {
                w = font.getStringWidth(ch);
            } catch (IllegalArgumentException missing) {
                ch = "?";
                w = font.getStringWidth(ch);
            }
            if (used+w*size/1000 > width) {
                lines.add(line.toString());
                line.setLength(0);
                used = 0;
            }
            used += w*size/1000;
            line.append(ch);
        }
        lines.add(line.toString());
        return lines;
    }

    private void text(String value,float x,float baseline,int size,Color color) throws IOException {
        canvas.beginText();
        canvas.setNonStrokingColor(color);
        canvas.setFont(font,size);
        canvas.newLineAtOffset(x,baseline);
        canvas.showText(value);
        canvas.endText();
    }

    private void rect(float x,float bottom,float width,float height,Color color) throws IOException {
        canvas.setNonStrokingColor(color);
        canvas.addRect(x,bottom,width,height);
        canvas.fill();
    }
}
