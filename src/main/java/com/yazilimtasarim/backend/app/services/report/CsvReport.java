package com.yazilimtasarim.backend.app.services.report;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class CsvReport implements Report {
    @Override
    public byte[] write(ReportData data) {
        var t = data.tournament();
        var csv = new StringBuilder("\uFEFF");
        row(csv,List.of("Turnuva","Tempo","Sistem","Oynanan tur","Planlanan tur"));
        row(csv,List.of(t.ad(), t.tempo(), data.format(), ""+data.roundsPlayed(), ""+t.turSayisi()));
        csv.append("\r\n");
        row(csv,ReportData.RANKING);
        data.rankingRows().forEach(values -> row(csv, values));
        csv.append("\r\n");
        row(csv,ReportData.GAMES);
        data.gameRows().forEach(values -> row(csv, values));
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void row(StringBuilder csv, List<String> fields) {
        csv.append(fields.stream().map(this::quote).collect(Collectors.joining(","))).append("\r\n");
    }

    private String quote(String field) {
        String clean = field.replaceAll("\\p{Cntrl}", " ").strip();
        if (!clean.isEmpty() && "=+-@".indexOf(clean.charAt(0)) >= 0) clean = "'" + clean;
        return "\"" + clean.replace("\"","\"\"") + "\"";
    }
}
