package com.placementtracker.backend.controller;

import com.placementtracker.backend.service.ReportExportService;
import java.time.LocalDate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports/export")
public class ReportController {
    private final ReportExportService reportExportService;

    public ReportController(ReportExportService reportExportService) {
        this.reportExportService = reportExportService;
    }

    @GetMapping("/excel")
    public ResponseEntity<ByteArrayResource> exportExcel() {
        return download(reportExportService.excel(), "placement_report_" + LocalDate.now() + ".xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }

    @GetMapping("/pdf")
    public ResponseEntity<ByteArrayResource> exportPdf() {
        return download(reportExportService.pdf(), "placement_report_" + LocalDate.now() + ".pdf",
                MediaType.APPLICATION_PDF_VALUE);
    }

    private ResponseEntity<ByteArrayResource> download(byte[] content, String filename, String contentType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        headers.setContentType(MediaType.parseMediaType(contentType));
        return ResponseEntity.ok().headers(headers).contentLength(content.length)
                .body(new ByteArrayResource(content));
    }
}
