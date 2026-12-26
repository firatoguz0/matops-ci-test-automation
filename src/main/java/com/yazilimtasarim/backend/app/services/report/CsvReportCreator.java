package com.yazilimtasarim.backend.app.services.report;

public class CsvReportCreator extends ReportCreator {
    public CsvReportCreator() { super("csv", "text/csv;charset=UTF-8"); }
    @Override protected Report createReport() { return new CsvReport(); }
}
