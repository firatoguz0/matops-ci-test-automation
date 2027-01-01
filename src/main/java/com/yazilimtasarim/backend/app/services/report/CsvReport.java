package com.yazilimtasarim.backend.app.services.report;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/** Türkçe Excel'de çift tıklayınca açılan CSV: sütunlar noktalı virgülle, ondalık virgülle ayrılır. */
public class CsvReport implements Report {
    @Override
    public byte[] write(ReportData data) {
        var t = data.tournament();
        var csv = new StringBuilder("\uFEFF");
        row(csv,List.of("Turnuva","Tempo","Sistem","Oynanan tur","Planlanan tur"));
        row(csv,List.of(t.ad(), t.tempo(), data.format(), ""+data.roundsPlayed(), ""+t.turSayisi()));
        csv.append("\r\n");
        row(csv,ReportData.RANKING);
        data.rankingRows().forEach(values -> row(csv, withDecimalComma(values)));
        csv.append("\r\n");
        row(csv,ReportData.GAMES);
        data.gameRows().forEach(values -> row(csv, values));
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    // Puan son sütundadır. 2.5 yazılırsa Türkçe Excel onu tarih sayabilir.
    private List<String> withDecimalComma(List<String> values) {
        var row = new ArrayList<>(values);
        row.set(row.size() - 1, row.get(row.size() - 1).replace('.', ','));
        return row;
    }

    private void row(StringBuilder csv, List<String> fields) {
        csv.append(fields.stream().map(this::quote).collect(Collectors.joining(";"))).append("\r\n");
    }

    private String quote(String field) {
        String clean = field.replaceAll("\\p{Cntrl}", " ").strip();
        if (!clean.isEmpty() && "=+-@".indexOf(clean.charAt(0)) >= 0) clean = "'" + clean;
        return "\"" + clean.replace("\"","\"\"") + "\"";
    }
}
