package com.yazilimtasarim.backend.app.services.report;

import java.io.IOException;

public abstract class ReportCreator {
    public record File(String name, String mime, byte[] bytes) {}

    private final String extension;
    private final String mime;

    protected ReportCreator(String extension, String mime) {
        this.extension = extension;
        this.mime = mime;
    }

    protected abstract Report createReport();

    public final File generate(ReportData data) throws IOException {
        String name = "matops-" + data.tournament().id() + "." + extension;
        return new File(name, mime, createReport().write(data));
    }
}
