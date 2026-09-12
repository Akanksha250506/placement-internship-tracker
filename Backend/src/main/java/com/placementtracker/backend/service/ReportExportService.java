package com.placementtracker.backend.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.placementtracker.backend.dto.DashboardStatsResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ReportExportService {
    private final ReportService reportService;

    public ReportExportService(ReportService reportService) {
        this.reportService = reportService;
    }

    public byte[] excel() {
        DashboardStatsResponse stats = reportService.dashboardStats();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            CellStyle headerStyle = headerStyle(workbook);
            addSummary(workbook.createSheet("Summary"), stats, headerStyle);
            addBreakdown(workbook.createSheet("Branch placements"), "Branch", stats.branchWisePlacements(), headerStyle);
            addBreakdown(workbook.createSheet("Company placements"), "Company", stats.companyWisePlacements(), headerStyle);
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not generate Excel report", exception);
        }
    }

    public byte[] pdf() {
        DashboardStatsResponse stats = reportService.dashboardStats();
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, output);
            document.open();
            document.add(new Paragraph("Placement Report"));
            document.add(new Paragraph("Total students: " + stats.totalStudents()));
            document.add(new Paragraph("Total placed: " + stats.totalPlaced()));
            document.add(new Paragraph("Placement percentage: " + stats.placementPercentage() + "%"));
            document.add(new Paragraph("Average package: " + money(stats.averagePackage())));
            document.add(new Paragraph("Highest package: " + money(stats.highestPackage())));
            document.add(new Paragraph(" "));
            addPdfBreakdown(document, "Branch-wise placements", "Branch", stats.branchWisePlacements());
            addPdfBreakdown(document, "Company-wise placements", "Company", stats.companyWisePlacements());
            document.close();
            return output.toByteArray();
        } catch (DocumentException | IOException exception) {
            throw new IllegalStateException("Could not generate PDF report", exception);
        }
    }

    private void addSummary(Sheet sheet, DashboardStatsResponse stats, CellStyle headerStyle) {
        addRows(sheet, new String[][]{{"Metric", "Value"}, {"Total students", String.valueOf(stats.totalStudents())},
                {"Total placed", String.valueOf(stats.totalPlaced())},
                {"Placement percentage", stats.placementPercentage() + "%"},
                {"Average package", money(stats.averagePackage())}, {"Highest package", money(stats.highestPackage())}}, headerStyle);
    }

    private void addBreakdown(Sheet sheet, String label, Map<String, Long> values, CellStyle headerStyle) {
        addRows(sheet, new String[][]{{label, "Placements"}}, headerStyle);
        int rowIndex = 1;
        for (Map.Entry<String, Long> entry : values.entrySet()) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(entry.getKey());
            row.createCell(1).setCellValue(entry.getValue());
        }
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void addRows(Sheet sheet, String[][] values, CellStyle headerStyle) {
        for (int rowIndex = 0; rowIndex < values.length; rowIndex++) {
            Row row = sheet.createRow(rowIndex);
            for (int columnIndex = 0; columnIndex < values[rowIndex].length; columnIndex++) {
                var cell = row.createCell(columnIndex);
                cell.setCellValue(values[rowIndex][columnIndex]);
                if (rowIndex == 0) cell.setCellStyle(headerStyle);
            }
        }
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void addPdfBreakdown(Document document, String title, String label, Map<String, Long> values) throws DocumentException {
        document.add(new Paragraph(title));
        PdfPTable table = new PdfPTable(2);
        table.addCell(new Phrase(label));
        table.addCell(new Phrase("Placements"));
        for (Map.Entry<String, Long> entry : values.entrySet()) {
            table.addCell(new Phrase(entry.getKey()));
            table.addCell(new Phrase(String.valueOf(entry.getValue())));
        }
        document.add(table);
    }

    private CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private String money(BigDecimal value) {
        return "INR " + value;
    }
}
