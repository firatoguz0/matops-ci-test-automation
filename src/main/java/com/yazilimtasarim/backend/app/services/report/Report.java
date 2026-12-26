package com.yazilimtasarim.backend.app.services.report;

import java.io.IOException;

public interface Report {
    byte[] write(ReportData data) throws IOException;
}
