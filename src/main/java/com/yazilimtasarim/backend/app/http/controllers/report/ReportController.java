package com.yazilimtasarim.backend.app.http.controllers.report;

import com.yazilimtasarim.backend.app.http.requests.FormRequest;
import com.yazilimtasarim.backend.app.security.middleware.Authenticate;
import com.yazilimtasarim.backend.app.services.report.ReportService;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.*;
import java.io.IOException;

@Component
public class ReportController {
    private final ReportService reports;
    public ReportController(ReportService reports) { this.reports = reports; }

    public ServerResponse show(ServerRequest request) throws IOException {
        var file = reports.download(Authenticate.user(request), FormRequest.id(request),
                request.param("format").orElse("pdf"));
        return ServerResponse.ok().contentType(MediaType.parseMediaType(file.mime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.name()).build().toString())
                .cacheControl(CacheControl.noStore()).body(file.bytes());
    }
}
