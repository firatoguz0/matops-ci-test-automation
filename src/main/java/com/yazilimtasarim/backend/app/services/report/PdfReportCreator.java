package com.yazilimtasarim.backend.app.services.report;

public class PdfReportCreator extends ReportCreator {
    public PdfReportCreator() { super("pdf", "application/pdf"); }
    @Override protected Report createReport() { return new PdfReport(); }
}
